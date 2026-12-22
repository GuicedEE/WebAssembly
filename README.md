# GuicedEE WebAssembly

WebAssembly is a core GuicedEE capability. Run Java in a browser with Wasm GC or build a standalone WASI command for Wasmtime. This repository maintains the runtime, compiler integrations, examples and compatibility checks.

**[Start with the step-by-step examples](https://github.com/GuicedEE/Examples/tree/master/WebAssembly)** · [Browser build](browser/README.md) · [Standalone setup](#reproduce) · [Support matrix](docs/browser-candidate-2.7.0-snapshot.md)

The matrix records the exact 2.7 snapshot dependencies, browser versions, tested operations and build hashes. Use it to check which features apply to each host.

**Current result.** The TeaVM 0.16 C → wasi-sdk route runs the real Guice
constructor, provider, singleton, scope and registered method-interception probes in Wasmtime with Guiced **2.7.0-SNAPSHOT**. Two separate WASI HTTP components
exercise raw outbound requests and a Guice-injected Jackson DTO client against
a loopback fixture. See the [standalone proof and clean-build instructions](docs/standalone-wasi-proof.md).
A separate [inbound JSON reactor](docs/inbound-json-proof.md) exercises one
bounded Guice-injected route behind WASI HTTP.

The [class-library continuation](docs/classlib-compatibility.md),
[C/WASI compatibility history](docs/c-wasi-compatibility.md), and
[original baseline](docs/results-2026-11-15.md) record the earlier gates.
The [Native Image assessment](docs/native-image-route.md) covers the executable,
Web Image, and LLVM-intermediate alternatives.

The following earlier local experiments used the GuicedEE 2.5.1 dependency baseline. Their saved evidence is retained for comparison.

**Current result: a real JWebMP Angular component generates TypeScript, HTML and SCSS in WASI, byte-identical to the JVM.**
The `c-angular-render` gate uses the injected Jackson 3 HTTP client and the actual
Angular configuration hook/component generator. All twelve generated files match,
including changed/empty DTOs and malformed-JSON recovery. The separate host gate
checks TypeScript, builds Angular production AOT and exercises the browser app.
See [the Angular generation report and qualification boundaries](docs/angular-generation-compatibility.md).
This first probe uses an explicit component registry and a host-supplied project
shell; full `TypeScriptCompiler.compileApp()` orchestration remains unqualified.

**A real plain JWebMP component also renders HTML/CSS in WASI, byte-identical to the JVM.**
The `c-jwebmp-render` gate fetches DTO lists through the injected Jackson 3 client, builds actual
JWebMP components with typed CSS, and compares eight outputs across changed/empty data and
malformed-JSON recovery. Both runtimes make five verified HTTP requests. See the
[rendering results, compiler repairs and exact scope](docs/jwebmp-render-compatibility.md),
or open the [saved WASI output preview](docs/jwebmp-render-evidence/inventory-preview.html).
This uses locked local JWebMP builds and an experimental component-only platform profile.
Full framework bootstrap and deployment remain separate qualifications.

The [Bootstrap component experiment](docs/bootstrap-render-compatibility.md) adds the
real Bootstrap plugin, a responsive DTO-backed card grid, and a separate Chromium
check using pinned browser assets. That browser check exposes existing Bootstrap 4
badge/collapse markup in the plugin's Bootstrap 5 profile; rendering parity alone
does not qualify these widgets.

**Real Guice-injected clients and selected Jackson 3 DTOs also run together in WASI.**
The `c-typed-http` component passes 150 real GET/POST requests, generic-list responses,
preparation/serialization failures, HTTP and JSON errors, deadlines, bounded bodies and recovery.
All five checkpoints pass under host resource limits of 64; both deliberate-leak controls fail
for resource exhaustion. See [the typed-client results and compatibility profile](docs/typed-http-compatibility.md).
This requires isolated Jackson and TeaVM adaptations. It qualifies an experimental synchronous
adapter, not the production Vert.x/Mutiny REST-client artifact, arbitrary DTOs or full GuicedEE.

**The separate raw transport gate continues to pass.**
The separate `c-http` component verifies GET, UTF-8 POST, status/body/header handling, connection refusal,
header/body deadlines, truncated and oversized bodies, and recovery/cleanup across 129 calls.
See [the outbound HTTP evidence and runtime limitation](docs/http-compatibility.md).
The existing GuicedEE REST-client API and its reactive contract remain separate gates.

**The previous milestone proves real Guice providers, singletons and custom request scopes in standalone Wasmtime.**
That probe verifies lazy providers, `@Provides`, scoped identity, resource cleanup, provisioning/cleanup
failures, interruption recovery and overlapping cooperative requests. All five checkpoints pass and it emits
`WASI_GUICE_SCOPES_OK providers singleton scope cleanup failures isolation`.
The TeaVM 0.16 C → wasi-sdk route uses the published GuicedEE Guice dependency, the isolated coroutine repair,
bounded reflection metadata and platform adapters. Two new compatibility repairs isolate monitor queues from
async collection methods and clear consumed fiber exceptions. This is a Windows-tested WASI command
module, with `-O0` C compilation and a 4 MiB C stack. It does not establish full GuicedEE, interception or WASI HTTP support.
See [the providers, scopes and failure-handling evidence](docs/scopes-compatibility.md),
[the coroutine repair and injection evidence](docs/coroutine-compatibility.md),
[the metadata continuation](docs/metadata-compatibility.md), [the futures continuation](docs/future-compatibility.md),
[the class-library continuation](docs/classlib-compatibility.md), [the C/WASI experiment](docs/c-wasi-compatibility.md)
and [the original baseline](docs/results-2026-11-15.md). The [Native Image assessment](docs/native-image-route.md)
also covers the existing executable, Web Image and LLVM-intermediate alternatives.

## Gates

| Probe | What it verifies | What it does not establish |
| --- | --- | --- |
| `c-angular-render` + host gate | PASS: real Angular component/configuration hook, injected DTO client, 12 exact JVM/WASI TS/HTML/SCSS matches, host TypeScript/production AOT, four browser cases and compiler failure controls | Full `compileApp()` project generation, arbitrary services/routes/plugins, or Angular compilation inside WASI; no deployment |
| `c-reflective-annotation` / `-legacy` | Reflection-only annotation getters compile and run with revision 5; revision 4 fails native compilation as expected | Complete annotation/compiler conformance |
| `c-monitor-gc` / `-legacy` | Monitors on objects and arrays survive nine forced collections; unrepaired comparison fails | Full shared-memory concurrency or GC conformance |
| `c-array-gc` / `-legacy` | Long/double arrays and decimal formatting survive twelve forced collections with consistent eight-byte allocation; unrepaired comparison fails | Exhaustive numeric or GC conformance |
| `c-jwebmp-render` | PASS: actual injected DTO client, real JWebMP component HTML/typed CSS, five HTTP requests per runtime, eight exact JVM/WASI output matches, escaping, repeat rendering, cleanup and decode recovery | Arbitrary plugins/CSS annotations, Angular generation, non-empty lifecycle hooks, full bootstrap or deployment |
| `c-bootstrap-render` | PASS: real Bootstrap grid/cards/buttons/badges/collapse markup, injected DTO client, five HTTP requests per runtime and eight exact JVM/WASI HTML/CSS matches | Browser gate is FAIL for legacy badge/collapse markup with Bootstrap 5; Angular generation/hooks excluded; no deployment |
| `c-deep-reflection` | PASS: stable annotations and generic parameters on deep class hierarchies with compiler revision 4 | General compiler/reflection conformance |
| `c-deep-reflection-legacy` | Same deep hierarchy on revision 3; retained as a runtime failure comparison | Valid lifetime of deep-vtable reflection data |
| `c-typed-http` | PASS: real Guice named/provider/singleton injection, selected Jackson 3 DTOs and generic lists, 150 actual HTTP requests, failure recovery and independent leak controls | Production REST-client/Vert.x/Mutiny API compatibility, arbitrary DTOs, TLS or full framework support |
| `c-http` | Real outbound WASI HTTP component: 129 Java-driven calls, server-observed requests, deadlines, bounded bodies and cleanup under resource limits; two expected-failure leak comparisons | HTTPS, streaming uploads, reactive APIs, JSON, Guice integration or full REST-client compatibility |
| `jvm` | All 24 tests work on the JVM, including DTO mapping, injected generic clients, scope lifecycle and failure recovery | WASI compatibility |
| `c-jackson` | Selected Jackson 3 DTOs, nested beans, annotated names, generic lists, numeric boundaries and mapping-error recovery in WASI, with the isolated Jackson profile | Stock-jar compatibility, records/builders, arbitrary DTO discovery or all Jackson modules |
| `c-numeric` | Binary64 subnormal, signed-zero and finite-extrema round trips with the optional decimal-synthesis repair | Exhaustive numeric conformance |
| `c-numeric-stock` | Same numeric workload without the repair; retained as a failure comparison | Correct subnormal round trips |
| `c-jackson-stock` | Same DTO workload with upstream Jackson jars; retained as a compiler failure comparison | Stock Jackson WASI compatibility |
| `c-typed-compiler` | Annotated generic parameters and primitive arrays across suspension with compiler revision 3 | General compiler correctness |
| `c-typed-compiler-legacy` | Same regression on compiler revision 2; retained as a failure comparison | Correct C generation for this workload |
| `baseline` | Java 25 bytecode compiles to WASI and runs in Wasmtime: allocation, collections, exceptions and stdout | HTTP/component interfaces or Guice |
| `guice-minimal` | A Wasmtime command constructs the service through Guice on the maintained C backend | Full Guice functionality |
| `guice` | Guice constructs a service through a provider, reuses a singleton, isolates request scopes and intercepts a registered method across two injectors | Full GuicedEE bootstrap, Vert.x CallScoper or integrations |
| `c-baseline` | Original Java probe through TeaVM 0.16 C + wasi-sdk | Guice or HTTP |
| `c-runtime` | Heap growth/GC, independent array clones and a cooperative timer | OS threads or general scheduler compatibility |
| `c-reflection` | Reflective constructor/method invocation, annotations, generics, boxed primitive parsers and target-exception wrapping | Complete JDK reflection or Guice |
| `c-guice-minimal` | The original C constructor-injection gate uses the same pinned compatibility stack as `guice-minimal` | Full framework compatibility |
| `c-guice-compat` | Constructor injection plus reflective invocation, generic metadata and exception checks in the same module | Interception in the reflection-only profile |
| `c-concurrency` | FIFO queue/iterator behavior, identity CAS/retry, owner-aware reentrant locking across cooperative threads, and explicit unsupported-operation checks | Shared-memory threads, blocking contention or conditions |
| `c-guice-classlib` | Constructor injection, FIFO queues, atomic updates, cooperative locking and unsupported locking operations in the same module | Full Guice, HTTP or complete JDK concurrency |
| `c-parking` | Permits, blocker tracking, timed parking, unpark and interruption | Shared-memory threading or production scheduling |
| `c-future` | Real Guava future probe with the released TeaVM compiler | Compiler success; retained as a failure comparison |
| `c-future-patched` | The same future probe with isolated coroutine fixes | Full Guice or complete JDK concurrency |
| `c-metadata` | Generic inheritance, type equality, Guice `TypeLiteral` capture, class names and member modifiers; explicit rejection of unavailable metadata | Injector creation or arbitrary dynamic reflection |
| `c-annotations` | Type-use and repeatable annotations, parameter metadata, annotated bounds and annotation defaults | Complete JDK reflection |
| `c-keyset` | Backed `ConcurrentHashMap.newKeySet`, insertion, iteration and null/capacity behavior | Shared-memory concurrency or the full map API |
| `c-guice-metadata` | PASS: real Guice injector creation, service construction and dependency injection with the optional metadata extension and compiler repair | Interception, HTTP or full GuicedEE |
| `c-guice-scopes` | PASS: providers, singleton/custom scopes, cleanup, failure recovery, interruption and overlapping cooperative requests | Vert.x CallScoper, cross-thread context transfer, contended singleton construction or HTTP |
| `c-monitor` | Monitor wait/notify-all/join with twelve waiters and an unrelated suspendable collection | General shared-memory synchronization |
| `c-monitor-legacy` | Same monitor regression without the compatibility extension; retained as a runtime failure comparison | Correct monitor setup in that program |
| `c-fiber-failure` | Repeated caught interruptions followed by successful sleeps and join | Host-trap recovery |
| `c-fiber-failure-legacy` | Same interruption regression without the compatibility extension; retained as a runtime failure comparison | Correct exception consumption |
| `c-coroutine` | Reduced resumed-loop/exception-handler regression on the earlier compiler backport; retained as a runtime failure comparison | Correct coroutine state preservation |
| `c-coroutine-patched` | The same resumed loop preserves parameters and ordering with the new SSA repair | General compiler correctness |
| `c-properties` | Java property initialization, override/clear behavior and configured WASI guest paths | Filesystem access |

Each gate returns nonzero on compilation failure, runtime failure, timeout, or missing success output.
The workflow keeps failed gates red and uploads their logs. A working baseline must not mask a failed Guice probe.

## Reproduce

Run the commands below from the repository root. Each Guice command independently builds the required compiler extensions and checks the Guice and AOP Alliance JAR hashes against the [pinned 2.7.0-SNAPSHOT inputs](docs/portable-baseline-2.7.0-snapshot.json). On Linux, the qualification run used a 32 MiB soft stack limit (`ulimit -s 32768`).

Requires JDK 25 and Python 3.12+ on x86-64 Windows or Linux. The Maven wrapper downloads Maven 4.0.0-rc-7.
The script downloads Wasmtime 50.0.1 into `.tools` and checks the official release archive SHA-256.
Set `WASMTIME` to use another local executable; its actual version is captured in the evidence.

The render gate also needs the checksum-locked local JWebMP/GuicedEE artifacts described in
[its reproduction instructions](docs/jwebmp-render-compatibility.md#reproduce).

```text
python scripts/run_probe.py jvm
python scripts/run_probe.py c-angular-render
python scripts/check_angular_host.py
python scripts/run_probe.py c-jwebmp-render
python scripts/run_probe.py c-bootstrap-render
# Separate browser behavior gate; currently fails for legacy badge/collapse markup:
python scripts/check_bootstrap_browser.py
python scripts/run_probe.py c-deep-reflection
python scripts/run_probe.py c-numeric
python scripts/run_probe.py c-numeric-stock
python scripts/run_probe.py c-typed-compiler
python scripts/run_probe.py c-typed-compiler-legacy
python scripts/run_probe.py c-jackson
python scripts/run_probe.py c-jackson-stock
python scripts/run_probe.py c-typed-http
python scripts/run_probe.py c-http
python scripts/run_probe.py baseline
python scripts/run_probe.py guice-minimal
python scripts/run_probe.py guice
python scripts/run_probe.py c-baseline
python scripts/run_probe.py c-runtime
python scripts/run_probe.py c-reflection
python scripts/run_probe.py c-guice-minimal
python scripts/run_probe.py c-guice-compat
python scripts/run_probe.py c-concurrency
python scripts/run_probe.py c-guice-classlib
python scripts/run_probe.py c-parking
python scripts/run_probe.py c-future
python scripts/run_probe.py c-future-patched
python scripts/run_probe.py c-metadata
python scripts/run_probe.py c-annotations
python scripts/run_probe.py c-keyset
python scripts/run_probe.py c-guice-metadata
python scripts/run_probe.py c-guice-scopes
python scripts/run_probe.py c-monitor
python scripts/run_probe.py c-monitor-legacy
python scripts/run_probe.py c-fiber-failure
python scripts/run_probe.py c-fiber-failure-legacy
python scripts/run_probe.py c-coroutine
python scripts/run_probe.py c-coroutine-patched
python scripts/run_probe.py c-properties
```

Logs and machine-readable results are under `target/evidence/<probe>`; Wasm output is under `target/wasi/<probe>`.
C-route output is under `target/c/<probe>`; its pinned, checksum-verified wasi-sdk 34 is downloaded into `.tools`.
The SDK download is approximately 619 MB on Windows or 192 MB on Linux. Set `WASI_SDK_PATH` for an existing SDK.
Dependencies resolve from Maven Central and the Guiced snapshot repository through an isolated `.cache/m2` repository and checked-in settings,
so locally modified DevSuite artifacts and personal Maven repository settings cannot silently influence the baseline.

The direct TeaVM 0.13 baseline uses this compiler command.

```text
./mvnw -B -ntp -s .mvn/experiment-settings.xml -gs .mvn/experiment-settings.xml -Dmaven.repo.local=.cache/m2 -Pwasi -DskipTests -Dprobe=baseline -Dprobe.mainClass=com.guicedee.wasi.experiment.BaselineProbe process-classes
```

Use `mvnw.cmd` on Windows. For the full Guice gate run `python scripts/run_probe.py guice`. The build JVM uses the pinned Guice enhancer emitter to generate the subclass for `GuiceProbe.Service.value()`. The WASI command calls its constructor and super-method trampolines directly. Guice selects the interceptors at runtime and supplies each instance’s callbacks. Additional intercepted types and methods require build-time registration.

## Deliberate boundaries

- The Guice command probes use `guiced.net.services:guice` and `aopalliance-core` from 2.7.0-SNAPSHOT, both pinned to `2.7.0-20261129.185613-6`.
- The plain `baseline` retains TeaVM 0.13.0 direct WASI. All five standalone Guice gates use TeaVM 0.16.0 C output, compiler backport revision 2 and wasi-sdk 34. Wasmtime runs the resulting command modules without a JavaScript host.
- The small explicit request scope tests Guice's `Scope` API. It is not a substitute for GuicedEE's Vert.x-backed `CallScoper`.
- The Guice probes emit WASI command modules. The outbound probes emit WASI HTTP components and use native loopback fixtures.
- Maven 4, Java 25, GuicedEE BOM, separate JPMS main/test modules, and test package conventions follow the GuicedEE Creator skill. Its full-framework bootstrap check is deliberately inapplicable here: these substrate probes must not start Vert.x through `GuiceApplication` before the compiler/Guice gates have been assessed.
- No existing framework source, repository, submodule registration, release workflow or default Maven plugin version is changed.


The earlier rendering experiments used GuicedEE 2.5.1; see their evidence for their exact inputs.

## Remaining application-generation work

The current Angular gate qualifies component generation with host compilation.
Full project scaffolding, explicit multi-component dependency/route discovery and
asset/dependency manifests remain separate work. The full Bootstrap run is deferred.
The experimental synchronous HTTP adapter does not qualify the production
Vert.x/Mutiny REST-client API or full framework bootstrap.

## Upstream references

- [TeaVM 0.13 Java 25 support](https://teavm.org/docs/release-notes/0.13.0.html)
- [TeaVM 0.13 compiler targets](https://github.com/konsoletyper/teavm/blob/0.13.0/tools/core/src/main/java/org/teavm/tooling/TeaVMTargetType.java)
- [GraalVM Web Image: JavaScript runtime requirement](https://www.graalvm.org/dev/reference-manual/web-image/)
- [Wasmtime release and archive checksums](https://github.com/bytecodealliance/wasmtime/releases/tag/v50.0.1)
- [WASI components and HTTP worlds](https://component-model.bytecodealliance.org/running-components/wasmtime.html)
