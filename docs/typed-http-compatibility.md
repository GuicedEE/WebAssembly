# Jackson 3 DTOs and an injected WASI client

Local experiment, 2026-11-16. No deployment or publication.

## Qualification boundary

This slice uses real Jackson 3.3.0 core/databind code, published GuicedEE Guice
2.5.1, TeaVM 0.16 C, wasi-sdk 34 and Wasmtime 50.0.1. Jackson requires a separate
experimental build, `3.3.0-guicedee-wasi-1`; stock Jackson jars are preserved.
The ordinary JVM build still uses stock Jackson 3.3.0. Jackson's annotations are
`com.fasterxml.jackson.core:jackson-annotations:2.22`, the annotations used by
Jackson 3, not Jackson 2 core/databind.

`WasiRestClient<Send, Receive>` is an experimental synchronous adapter. It follows
the existing GuicedEE client's `writeValueAsBytes`, full `JavaType` construction,
`readValue`, empty-response and HTTP-error flow. It does **not** compile or qualify
the production `com.guicedee:rest-client` artifact. Its Vert.x transport, scanner,
default mapper customizations, telemetry and Mutiny `Uni` contract remain separate
work. The production repositories are untouched by this experiment.

## Workload

- Named GET, POST and `List<Item>` clients are supplied by real Guice `@Provides`
  methods and injected into an application constructor. An injected provider
  resolves the same singleton client; injector creation sends no requests.
- Jackson handles registered, public mutable POJOs, nested DTOs, `@JsonProperty`,
  `ArrayList`-backed generic lists, Unicode, escaped text, null, boolean, integer,
  double and long fields. The integer case exceeds JavaScript's safe integer range.
- Malformed JSON, wrong numeric types and unknown properties are rejected. A later
  valid mapping must succeed after each error. Numeric checks include signed zero,
  subnormal values and finite extrema, using bit comparisons.
- Guest requests use standard `wasi:http/outgoing-handler@0.2.0`, with UTF-8 path
  and query encoding, JSON Accept/Content-Type headers and an independent fixture
  nonce header. The fixture records and validates the real request bodies and URLs.
- HTTP errors preserve status/body; decode and transport failures preserve context
  and causes. Missing path parameters and failing getters must send no request.
  All host resources close before Jackson deserializes response bytes.
- The combined acceptance workload passes 150 calls with recovery after every
  status, mapping, deadline, response-size and truncated-stream failure. It runs
  with both host resource limits set to 64 and independent deliberate-leak controls.

## Compatibility work

The reproducible source adaptation is in
[`build_jackson_profile.py`](../scripts/build_jackson_profile.py). It verifies
upstream source and binary SHA-256 values, emits reviewable source diffs, compiles
only changed classes, and builds separately versioned jars in the isolated Maven
repository. It retains Jackson's parser, type resolution and bean mapping rather
than substituting a JSON codec.

The profile currently adapts 23 source files. The stock-jar gate records 37
missing or unsupported API diagnostics, including MethodHandles/VarHandles,
concurrent cache structures and optional platform types. Both the positive gate
and the stock failure are retained under `typed-http-evidence/`.

The profile adapts method-handle-based member access to the qualified reflection
path, uses a bounded LRU cache and non-recycling buffer pool, and replaces buffer
slot VarHandles with non-suspending operations in the cooperative guest. Those
cache and slot implementations do not support parallel OS threads. Floating-point
output uses Jackson's JDK-style fallback instead of its VarHandle-based fast writer.
It also guards an empty-list `removeIf` mismatch in TeaVM.

Reflection registration is explicit: the selected DTO members, injection
constructors and provider methods. Probe main methods and unrelated service
methods are not registered as reflective call targets. Native address-bearing
methods live outside the application reflection package.

Generic interface metadata now follows the guest class hierarchy. It projects
matching generic signatures through host JDK intermediate interfaces, preserving
type-variable ownership, without claiming that TeaVM implements Java 25's
`Constable`, `ConstantDesc` or `SequencedCollection` interfaces where it does not.

The reduced numeric regression found TeaVM rounding `Double.MIN_VALUE` to zero,
including through Jackson's fast parser fallback. The optional compatibility
plugin repairs decimal synthesis near underflow with integer arithmetic and
nearest-even rounding; normal-range synthesis remains TeaVM's implementation.
This is evidence for the tested boundaries, not an exhaustive numeric conformance
suite.

The combined program also needs compiler repair revision 3. TeaVM's C emitter
omitted a comma between annotation and generic-type parameter initializers.
Its type inference also followed an erased `Fiber.popObject()` array reference
when typing primitive array loads after suspension. That could classify a double
as a GC root or assign a pointer to a numeric register. The repair uses the
primitive array-load opcode for the result type; object-array inference remains
unchanged. `c-typed-compiler` exercises annotated generic constructor parameters
and double, float, integer and long arrays across actual timer suspension. The
revision-2 comparison is `c-typed-compiler-legacy`.

Parameter metadata is evaluated only for the requested executable. The regression
also keeps a directly called generic helper outside reflection registration:
inspecting the annotated constructor must not resolve that unrelated helper's
method variables. This preserves the explicit reflection boundary rather than
registering every helper merely to satisfy eager metadata evaluation.

## Explicit exclusions

- Record DTOs, builder DTOs, arbitrary reflective DTO discovery, arbitrary
  collection implementations, optional desktop/XML/SQL types, Java-time DTO
  handlers, UUID DTO handlers and Locale map keys are outside the profile.
- Guice-composed builder/external-type-id deserialization exposed a separate
  TeaVM coroutine compiler failure. The profile rejects builder deserialization;
  the original failure is retained in `typed-http-evidence/`.
- Authentication flows, arbitrary custom headers, HTTPS/TLS, redirects, service
  discovery and the full GuicedEE endpoint annotation/options model are unqualified.
- Requests are GET/POST, with uploads bounded to 4 KiB. Responses are bounded by
  the selected endpoint. Deadlines cover first-byte and between-byte waits, not a
  total streaming duration. The process watchdog is a separate backstop.
- No asynchronous `Uni`, cancellation, shared-memory thread safety, full GuicedEE
  lifecycle, JWebMP rendering or Angular compilation claim follows from this gate.

The transport retains the earlier Wasmtime request-options workaround: it passes
no owned request-options handle and enforces deadlines through standard WASI
clocks/poll. See [the HTTP report](http-compatibility.md).

## Reproduce

```text
python scripts/run_probe.py jvm
python scripts/run_probe.py c-numeric
python scripts/run_probe.py c-typed-compiler
python scripts/run_probe.py c-jackson
python scripts/run_probe.py c-typed-http
python scripts/run_probe.py c-http
python scripts/run_probe.py c-metadata
python scripts/run_probe.py c-guice-scopes
```

Failure comparisons (nonzero exit is expected):

```text
python scripts/run_probe.py c-numeric-stock
python scripts/run_probe.py c-jackson-stock
python scripts/run_probe.py c-typed-compiler-legacy
```

Current runs write logs/results under `target/evidence/<gate>/`. The HTTP runner
also captures traffic, component imports, artifact hashes and source hashes.
Snapshots are under [`typed-http-evidence/`](typed-http-evidence/).

The combined build uses an 8 GiB maximum compiler heap, `-O0` C compilation and a
4 MiB C stack. These are feasibility settings; artifact size, startup costs and
throughput are not production performance qualifications. The new workflow gates
are prepared locally; this session does not run or publish GitHub Actions.

## Local acceptance results

All positive gates below pass on Windows with the pinned Wasmtime 50.0.1 runtime.
The three failure comparisons remain failures; their nonzero exit codes are
expected and are not relabelled as successful compilation or execution.

| Gate | Result |
| --- | --- |
| `jvm` | PASS, 24 tests using unmodified Jackson 3.3.0 |
| `c-jackson` | PASS, selected DTO workload with `3.3.0-guicedee-wasi-1` |
| `c-typed-http` | PASS, all five checkpoints and 150 independently observed requests |
| `c-numeric` | PASS, exact tested binary64 boundaries |
| `c-typed-compiler` | PASS, compiler revision 3 and lazy parameter-metadata regression |
| `c-http` | PASS, original 129-call raw transport and both leak controls |
| `c-annotations`, `c-metadata`, `c-guice-scopes` | PASS after the metadata change |
| `c-numeric-stock` | Expected runtime failure: smallest subnormal rounds to zero |
| `c-typed-compiler-legacy` | Expected C compilation failure: primitive array types and annotated generic initializer |
| `c-jackson-stock` | Expected Java-to-C failure: 37 missing/unsupported API diagnostics |

The typed fixture observed 75 encoded DTO GETs; one POST, list GET and empty GET;
and nine requests to each of eight failure endpoints. Preparation and getter
serialization failures produced no HTTP request. Every handled failure was
followed by a successful DTO GET. Host resources were released before decoding.

Both host limits were 64. The normal run exited 0; the deliberately leaked future
failed with `store handle limit exceeded`, and the owned-options comparison
failed with `resource table has no free keys`. Both controls exited 1. Fixture
threads were joined and sockets closed. This checks the bounded synchronous
workload; it is not an arbitrary-duration or concurrent-load test.

The combined component is **51,796,981 bytes** at `-O0` (approximately 49.4 MiB).
SHA-256: `1b0f8a73290d6240aaf6032598047772fcec9606ceff445e5279fdc83a186a12`.
The captured source hashes and artifact hash were checked against the completed
working tree. Review the [machine-readable result](typed-http-evidence/c-typed-http/result.json),
[runtime output](typed-http-evidence/c-typed-http/execute-http.log),
[server traffic](typed-http-evidence/c-typed-http/http-requests.json),
[Jackson adaptations](typed-http-evidence/jackson-profile/) and
[compiler adaptations](typed-http-evidence/compiler-revision-3/).

No repository push, release publication, website change or deployment was performed.
