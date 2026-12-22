# First useful WASI workloads

Decision proposal, based on the local GuicedEE/JWebMP sources reviewed on 2026-11-16.
The target remains standalone WASI server/edge execution. This document defines the next
experiments; it is not evidence that the listed integrations already work.

Update: bounded outbound HTTP, selected Jackson 3/injected-client composition, and
an actual JWebMP HTML/CSS rendering comparison now pass locally. See [HTTP results](http-compatibility.md),
[the experimental typed-client profile](typed-http-compatibility.md), and
[the JWebMP output comparison](jwebmp-render-compatibility.md). The typed client
uses patched Jackson 3 and an explicit synchronous adapter. Production REST-client
and reactive API compatibility, broader application transformation and Angular generation
remain outstanding.

## Recommended slice

Start with an injected outbound REST client, typed JSON, and a small Java validation or
transformation service. Then feed its result into a real JWebMP component renderer.
This gives the existing Guice work an application purpose: fetch data, apply Java logic,
and produce a useful result inside WebAssembly.

| Order | Capability | Initial scope and qualification boundary |
| --- | --- | --- |
| 1 | Outbound HTTP transport | Real GET/POST from the compiled Java guest through `wasi:http`; bounded bodies, status/headers, failures, resource release. First prove raw bytes independently of JSON and reactive libraries. |
| 2 | JSON and typed REST client | Selected DTOs and explicit Guice-injected GET/POST clients now pass in the experimental Jackson profile, including generic lists, path/query encoding and JSON headers. Qualify Mutiny `Uni` and the production artifact separately before claiming existing API compatibility. |
| 3 | Application validation and transformation | A real pure-Java service operating on the DTOs. This does not imply that an entire Bean Validation provider works. |
| 4 | JWebMP rendering | Selected component passes: fetched DTO lists become actual JWebMP HTML/typed CSS, with eight exact JVM/WASI output matches. Explicit empty hooks and deterministic IDs bound this profile. Angular source generation is a later gate; invoke Node/npm outside the guest. |
| Alongside | Configuration and diagnostics | Explicit host-supplied endpoint configuration, credential headers, request identifiers and basic logs. Full MicroProfile Config, service discovery, OAuth token management and OpenTelemetry SDK support remain separate qualifications. |

An inbound HTTP handler can follow once the workload is useful. Database drivers, Hibernate,
messaging, clustering, WebSockets and a complete Vert.x runtime are outside this first slice.

## What needs to change for the REST client

The current `com.guicedee:rest-client` cannot simply be added to the passing Guice probe.
Its `RestClient` constructor takes a Vert.x `WebClient`. `doSend` combines URI preparation,
Vert.x buffers and requests, Jackson serialization, telemetry, Vert.x `Future`, and Mutiny
`Uni`. The registry also obtains endpoint metadata from GuicedEE's scan result.
The module descriptor requires Vert.x, GuicedEE bootstrap, telemetry, ClassGraph and Jackson.

The eventual production design is a shared request/response contract and endpoint/codec logic, with
transport implementations for the existing JVM path and for WASI. A small explicit binding
module should replace framework-wide discovery in the first experiment. Work toward reusing
or extracting the actual client logic; a lookalike client alone does not qualify the existing
GuicedEE artifact.

The passing HTTP gates use the standard `wasi:http/outgoing-handler` component import.
They package the TeaVM C Preview 1 command with generated bindings and the pinned adapter;
Wasmtime supplies HTTP to the guest. HTTPS/TLS remains a separate qualification.

The transport must document which existing endpoint options it supports. Pool sizing, TLS
configuration and other Vert.x-specific options must not be silently treated as equivalent
host settings. Begin with supplied bearer/API-key headers; qualify OAuth acquisition,
refresh and client certificates independently.

## Acceptance gates

1. Pin the component bindings/adapter and runtime versions. Make an actual guest-originated
   HTTP request against a local test server. Capture the guest imports and server-observed
   method, URL, headers and body; no canned response or mock transport counts as this gate.
2. Exercise GET, POST, empty responses, non-2xx status, refused connections and deadlines.
   Bound body size and release streams, responses, futures and pollables on both success
   and failure. A later request must still succeed after each handled failure.
3. Run the selected Jackson 3 DTO round trips on JVM and WASI, including malformed input.
   If that path fails, record it as a blocker; a substitute codec would be a separately
   labelled experiment, not proof of Jackson or current REST-client compatibility.
4. Compose the transport, codec and endpoint logic through actual Guice bindings. Qualify
   lazy `Uni` execution, completion, failure and cancellation before claiming that API.
   Document how cancellation reaches host resources and how request scope spans completion.
5. Fetch JSON, validate/transform it, render a real JWebMP component, and compare its output
   with the same JVM workload. Keep Angular compilation as a distinct external build step.

These are local experiments. They do not require deployment or a public website change.

## Browser distinction

JWebMP's existing `INgRestClient` generates Angular `HttpClient` services. That browser code
already performs HTTP calls without WebAssembly. A future browser-Wasm version of the Java
logic would need a browser transport adapter; passing WASI tests would not prove that target.

## Source anchors

Reviewed in the sibling `C:/Java/DevSuite` working tree:

- `GuicedEE/rest-client/src/main/java/module-info.java`: runtime dependency requirements.
- `GuicedEE/rest-client/src/main/java/com/guicedee/rest/client/RestClient.java`: constructor,
  `doSend`, serialization, response mapping and authentication.
- `GuicedEE/rest-client/src/main/java/com/guicedee/rest/client/implementations/RestClientRegistry.java`:
  scan-based endpoint discovery and environment substitution.
- `GuicedEE/rest-client/src/main/java/com/guicedee/rest/client/annotations/EndpointOptions.java`:
  transport-specific settings that need an explicit support matrix.
- `JWebMP/plugins/tsclient/src/main/java/com/jwebmp/core/base/angular/client/services/interfaces/INgRestClient.java`:
  generated Angular `HttpClient` injection and request execution.
- `JWebMP/plugins/angular/src/main/java/com/jwebmp/core/base/angular/services/compiler/processors/AngularModuleProcessor.java`:
  injected components rendered with `toString(0)` and `renderCss(1)`.
- `JWebMP/plugins/angular/src/main/java/com/jwebmp/core/base/angular/services/compiler/setup/AngularAppSetup.java`:
  external build commands use `ProcessBuilder`.

External contracts: [WASI HTTP 0.2 outgoing handler](https://github.com/WebAssembly/wasi-http/blob/v0.2.0/wit/handler.wit)
and [Wasmtime's WASIp2 HTTP implementation](https://docs.wasmtime.dev/api/wasmtime_wasi_http/p2/index.html).
The latter tracks development documentation; implementation must use the selected runtime's
matching interfaces rather than assume the latest host API matches the pinned experiment.
