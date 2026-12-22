# Outbound HTTP component probe

Local Windows results, 2026-11-16. No deployment, publication or remote CI run.

`python scripts/run_probe.py c-http` builds actual Java request/assertion code through
TeaVM 0.16 C and wasi-sdk 34, then packages it as a component using wit-bindgen 0.63.0,
wasm-tools 1.263.0 and Wasmtime's 50.0.1 Preview 1 command adapter. The guest imports
`wasi:http/outgoing-handler@0.2.0` and exports `wasi:cli/run@0.2.12`.
There is no native process implementing HTTP on behalf of a core Wasm command, and no JS host.
The small C guest bridge calls generated standard WASI bindings; Wasmtime supplies networking.

The normal probe passes **129 calls**, of which **120 reach the loopback HTTP server**;
the other nine deliberately target a reserved non-listening port. Assertions execute in
the Java-compiled guest. The runner independently checks the method, raw query string,
headers and exact UTF-8 POST bytes observed by the server. A random token is carried in
requests, echoed in response headers and returned in the GET body for each execution.

## Verified behavior

| Case | Assertion |
| --- | --- |
| GET | Encoded query reaches the server unchanged; status, response header and body match |
| POST | UTF-8 JSON-shaped bytes, including accented and non-ASCII characters, arrive and echo unchanged; status 201 |
| Empty response | 204 produces an empty body |
| HTTP errors | 404 and 500 retain their status and error body; they are HTTP responses, distinct from transport failures |
| Transport error | Connection refusal reports the WASI connection-refused error; the Windows fixture needs a 4-second allowance for its roughly 2-second refusal path |
| Header deadline | Guest returns a timeout around 200 ms while the server delays headers for 800 ms |
| Body deadline | Guest receives the first two bytes, then times out while the server delays the remainder |
| Oversized response | An 8 KiB response exceeds the selected 32-byte bound and is rejected without overflowing the output buffer |
| Truncated response | A body shorter than Content-Length produces a stream error, not success |
| Recovery | A successful GET follows every handled HTTP error, transport error, timeout, size rejection and truncated body |
| Repetition | Nine rounds of failure/recovery checks, with zero remaining tracked guest resources after every completed call |

The POST payload is raw bytes. This does **not** establish JSON parsing or Jackson compatibility.

## Cleanup and independent failure controls

The normal component runs with both `max-resources=64` and `max-component-handles=64`.
Pollables are dropped before their stream/future parents; body streams, responses,
headers, timers and futures are released on success, error and timeout. Canonical-ABI
result allocations and owned stream-error handles are freed too. Request ownership
transfers to the host, and completed outgoing bodies are explicitly finished.
On failure or deadline, dropping unfinished bodies/futures releases the guest resources.
This verifies bounded resource reuse, not an assertion about instantaneous TCP closure
or a host process having zero background tasks at every instant.

Two separately compiled comparisons must fail with actual runtime resource exhaustion:

- `http-leak.wasm` deliberately skips the future-response drop while keeping the local
  counter at zero. Wasmtime's independent limit catches it, so the test does not merely
  trust its own bookkeeping.
- `http-owned-options.wasm` transfers a newly allocated request-options resource on
  each call, as the WIT interface specifies. The pinned host exhausts its resource table.
  The normal path avoids that host limitation as described below.

Both retain nonzero process exit codes and must lack the final success marker. An
arbitrary assertion failure, process timeout or compilation error does not count as
a successful failure control. All local fixture threads are joined and sockets closed.

## Pinned host limitation and deadline implementation

Wasmtime 50.0.1's [outgoing-handler implementation](https://github.com/bytecodealliance/wasmtime/blob/v50.0.1/crates/wasi-http/src/p2/http_impl.rs)
clones options through `table.get` while deleting the transferred request. It does not
delete the transferred options entry. Its [bundled WIT](https://github.com/bytecodealliance/wasmtime/blob/v50.0.1/crates/wasi-http/wit/deps/http.wit)
also declares owned options, so changing WIT versions alone would not solve this.
The comparison reproduces resource exhaustion with otherwise identical guest code.

The passing path supplies `none` for options and enforces deadlines in the guest using
standard WASI monotonic clocks and polling. The response future is polled alongside a
deadline timer; body readiness is polled against a deadline renewed after nonempty reads.
Timeout is a distinct guest outcome, not a fabricated WASI HTTP error tag.
These are first-response and between-bytes deadlines, not an overall streaming duration
limit. The entire test also has a separate process watchdog that cannot count as success.

The C bridge blocks its one guest execution thread while polling. It does not claim
TeaVM cooperative scheduling, concurrent requests or Mutiny cancellation integration.
Uploads are bounded to 4 KiB; streaming upload backpressure is not qualified.
HTTP is tested over local loopback. HTTPS/certificates, redirects, retries, trailers,
OAuth flows, Guice composition and the production REST-client API remain untested.

## Reproduction and evidence

```text
python scripts/run_probe.py c-http
python scripts/run_probe.py jvm
```

The HTTP command checks tool downloads against pinned SHA-256 values, compiles all
three variants, validates their components, captures the inferred WIT, runs a fresh
fixture for each variant, and preserves result codes and traffic. C uses `-O1` and a
1 MiB stack. Explicit flushing preserves the Java diagnostic output on failure.

The normal artifact is `target/c/c-http/http.wasm`. Build/runtime logs and result
manifests are under `target/evidence/c-http/`; retained snapshots are in
[http-evidence](http-evidence/). The [result manifest](http-evidence/result.json)
contains artifact/source hashes, checkpoints and server request counts.
The component is 666,552 bytes, SHA-256
`96acc4b0582e4e52e12d1def2a26d1be27709665b3e6bb64e786e666fffa39dd`.
The supplementary [build-input manifest](http-evidence/build-inputs.json) records 431
source/generated-input hashes. All 20 existing JVM tests pass with no failures, errors
or skips. That regression suite is separate; it does not execute this native HTTP bridge.
