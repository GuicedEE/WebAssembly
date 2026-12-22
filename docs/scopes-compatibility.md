# Providers, singleton and request-scope continuation

This extends [the constructor-injection milestone](coroutine-compatibility.md) with a separate
`c-guice-scopes` gate. It uses the actual published GuicedEE Guice 2.5.1 artifact, Guava 33.8.0-jre,
TeaVM 0.16 with the existing revision-2 coroutine repair, wasi-sdk 34 and standalone Wasmtime 50.0.1.
The same assertions run on the JVM. No production GuicedEE source or deployment is involved.

**The full scope probe passes in standalone Wasmtime.** All five checkpoint markers are present, followed by
`WASI_GUICE_SCOPES_OK providers singleton scope cleanup failures isolation`, with process exit zero.
The local Windows build is a 12,551,313-byte WASI command compiled at `-O0` with a 4 MiB C stack.
It is not an HTTP component or a deployed GuicedEE service.

## Local results (2026-11-15 UTC)

| Gate | Result |
| --- | --- |
| `jvm` | PASS: 20 tests, zero failures, errors or skips |
| `c-guice-scopes` | PASS: all five assertion groups and final marker |
| `c-monitor` | PASS: twelve waiters, notification and join despite an unrelated async collection |
| `c-monitor-legacy` | FAIL as expected: invalid monitor ownership in the reduced regression |
| `c-fiber-failure` | PASS: repeated interruption/recovery and subsequent sleep/join |
| `c-fiber-failure-legacy` | FAIL as expected: the consumed interruption is replayed at the next sleep |
| `c-guice-metadata` | PASS: original constructor-injection regression |
| `c-reflection` | PASS: construction/invocation, generic fields, parsers and exception wrapping |
| `c-metadata` | PASS: generic/type metadata, member modifiers and unavailable-metadata rejection |
| `c-annotations` | PASS: type-use/repeatable annotations, parameters, bounds and defaults |
| `c-future-patched` | PASS: real Guava future completion, failure, cancellation, timeouts and interruption |
| `c-concurrency` | PASS: queue/atomic/lock behavior and deliberate unsupported-operation checks |

The two comparison failures retain nonzero exit codes. Their success markers are absent; neither is counted
as a passing runtime. These are local Windows results. The workflow is prepared but has not been run remotely
for this continuation, and nothing has been deployed.

In total, nine WASI gates pass. The [source manifest](scopes-evidence/source-inputs.json) records 73 source/build
input hashes, verifies eleven Wasm checksums (including both comparisons), and checks the selected Guice/Guava
class bytes against their isolated input jars. The revision-2 compiler artifact is unchanged from the prior
milestone. [The scope result](scopes-evidence/c-guice-scopes-result.json) records all five checkpoints, and
[the runtime log](scopes-evidence/c-guice-scopes-stdout.txt) retains the actual successful execution.

## Behavior under test

| Area | Assertions |
| --- | --- |
| Providers | `Injector.getProvider` and injected `Provider<T>` are lazy; an explicit provider class receives its own injected dependency; unscoped calls create fresh values |
| Provider methods | Real `@Provides` methods receive injected arguments and honor singleton and custom scope annotations |
| Singletons | Annotation-based and provider-method singletons retain identity within one injector; different injectors have different instances |
| Request scope | An annotation registered with `bindScope` selects the custom scope; repeated resolution reuses a value; the next request gets a fresh value; a captured provider resolves the current request |
| Ownership | A linked alias reuses its resource without double disposal; request exit does not dispose the fixture's injector singleton |
| Guards | Lookup before/after a request or during disposal is rejected; nested entry and entry during disposal are rejected; another thread cannot close the request |
| Disposal | Successfully created scoped resources close in reverse completion order; dependent services close before their dependencies; repeated close is harmless; retained request handles release their object caches |
| Provisioning failures | Constructor, provider and singleton failures preserve causes and diagnostics; failed values are not cached; retry succeeds; eager-singleton failure rejects injector creation |
| Aborted requests | An escaping provisioning failure still disposes already-created dependencies; a body failure closes resources and leaves the next request usable |
| Cleanup failures | One failed close does not stop remaining closes; all cleanup failures are retained; a body failure remains primary and cleanup is suppressed; context removal still occurs |
| Interruption | Java interruption unwinds the request, disposes resources and clears the request context |
| Overlap | Two logical Java threads hold separate request contexts, share an already-initialized injector singleton, and preserve their own scoped values across suspension; worker cleanup leaves the parent request intact |

## Scope ownership and limits

`ManagedRequestScope` implements Guice's `Scope` interface. Guice creates providers, resolves dependencies,
applies scopes and wraps provisioning errors. The experimental scope owns its cache and disposal policy;
automatic resource closing is supplied by this experiment, not claimed as a built-in Guice lifecycle feature.
The module assigns request scope only to request-owned resources. Aliasing an externally owned singleton
through a request-owned key is outside this ownership policy.

The scope keeps a context per logical Java thread with `ThreadLocal`. Request entry returns an `AutoCloseable`
handle used with try-with-resources. During close, lookup and new entry are disabled, the cache is cleared,
each registered resource is attempted once by identity, and the thread-local context is removed in `finally`.
The first cleanup failure is the cause of `CleanupException`; subsequent cleanup failures are suppressed.
When request work already failed, Java's try-with-resources retains that work failure as primary.

This is not GuicedEE's Vert.x-backed `CallScoper`. There is no HTTP/component adapter or implicit context
transfer between threads. WASI uses the existing cooperative scheduler, not shared-memory worker threads.
Singleton identity and retry are tested; contended singleton construction is not. Circular proxies are
explicitly disabled, and interception remains unsupported in this reflection-only profile. Java exception
unwinding and interruption are covered; host termination/traps are not a resource-cleanup guarantee.

## Reflection registration correction

The first C build exposed a registration bug: the application-package rule also exposed fields and methods
of TeaVM-generated annotation helper classes. Their native-data structures have no Java class metadata,
so the C compiler rejected references to missing class symbols. Reflection registration now checks that
each application type has an actual class file in TeaVM's input resources. Generated implementation details
are excluded; application scope annotations and provider methods remain real runtime metadata.

## Monitor queue isolation

Overlapping requests exposed a second issue after the providers and failure checks began running: the full
program makes collection interface methods part of TeaVM's async method families. That also inserts coroutine
split points into `Object.waitImpl`'s callback setup, whose private waiter queue is declared as `Queue`.
`Fiber.suspend` has already marked the fiber suspending when it calls this setup callback. The generated check
therefore returns after adding the waiter, before releasing the monitor. The worker then reaches `join` cleanup
with its completion monitor still owned by the waiting parent. The observed failure is `IllegalMonitorStateException`.

The compatibility extension replaces only the two private monitor FIFOs with `MonitorQueue`, which has no
collection interfaces. Its add/remove/empty operations are synchronous, preserve FIFO order, grow as needed,
reject null/empty removal, and clear removed references. The transformer validates the expected fields and
operations. Guice, public collection implementations, monitor ownership checks, wait/notify and callbacks remain
in place. This is a bounded compatibility repair, not a general fix for async-family overapproximation.

`MonitorProbe` includes an unrelated queue whose `add` suspends, then exercises twelve waiting threads,
`notifyAll` and `join`. The comparison gate omits the compatibility extension; the repaired gate includes it.
The full Guice gate independently exercises actual request contexts across a worker suspension.

The revision-2 compiler repair, class-library substitutions and C adapters are unchanged. Both injector gates
retain `-O0` C compilation and a 4 MiB C stack for functional validation.

## Recovery after asynchronous failure

After the monitor repair, the full probe exposed a stale interruption on the next successful `join`.
TeaVM 0.16's `Fiber.suspend` rethrows the saved exception on resumption without clearing it. A later successful
callback sets the result but leaves that old exception in place. The compatibility transformer now clears the
saved exception immediately before rethrowing it, preserving the same throwable for the current caller while
preventing a subsequent suspension from replaying it. The transformer requires exactly one matching throw site.

`FiberFailureProbe` alternates a caught interruption and a successful sleep three times, then starts and joins
a worker. The comparison gate uses the same compiler revision without the compatibility extension. This also
verifies that recovery includes later asynchronous work, not only synchronous request creation.

## Reproduce

```text
python scripts/run_probe.py jvm
python scripts/run_probe.py c-guice-scopes
python scripts/run_probe.py c-monitor
python scripts/run_probe.py c-monitor-legacy
python scripts/run_probe.py c-fiber-failure
python scripts/run_probe.py c-fiber-failure-legacy
python scripts/run_probe.py c-guice-metadata
python scripts/run_probe.py c-reflection
python scripts/run_probe.py c-metadata
python scripts/run_probe.py c-annotations
```

The scope gate prints a checkpoint after each of its five assertion groups and emits
`WASI_GUICE_SCOPES_OK providers singleton scope cleanup failures isolation` only after all groups pass.
Each failure retains a nonzero process exit. Runtime/compiler logs are under `target/evidence/<probe>`.
The prepared GitHub workflow includes the new gate; no remote run is implied by local validation.

Contract references: [Guice custom scopes](https://github.com/google/guice/wiki/CustomScopes) and
[Guice singleton/scope semantics](https://github.com/google/guice/wiki/Scopes).
