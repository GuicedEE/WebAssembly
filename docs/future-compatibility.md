# Futures and cooperative parking continuation

Historical futures milestone. The later [metadata continuation](metadata-compatibility.md) adds three passing
WASI probes and moves the full Guice gate beyond its missing APIs to a separate coroutine compiler assertion.
The results below remain evidence for the earlier source revision.
The subsequent [coroutine repair](coroutine-compatibility.md) passes the constructor-injection gate in Wasmtime.

Windows validation on 2026-11-15 adds a working standalone-WASI gate for real Guava `SettableFuture`.
It uses TeaVM 0.16 C output, wasi-sdk 34 and Wasmtime 50.0.1, with the restricted class library and
an explicitly labelled compiler backport. This is a command-module experiment, not a WASI HTTP component.

## Results

| Gate | Result |
| --- | --- |
| `jvm` | PASS: 8 tests, zero failures, errors or skips |
| `c-parking` | PASS: permits, blocker tracking, timeout, unpark and interruption |
| `c-future` | FAIL: released compiler crashes with an entry-block liveness index exception |
| `c-future-patched` | PASS: real Guava completion, listeners, failure, cancellation, delegation, timeout, multiple waiters and interruption |
| `c-guice-classlib` | FAIL: 11 missing-API diagnostics, down from the previous 17 |
| `c-concurrency` | PASS: previous queue/atomic/lock behavior and deliberate unsupported-operation checks |
| `c-reflection` | PASS: previous constructor, annotation, generic-field and method checks |

The same Java assertions execute against the JDK on the JVM and the cooperative implementation in Wasmtime.
The future probe checks both already-completed futures and suspended waiters: successful completion wakes two
waiters; exceptional completion preserves the cause; cancellation wakes a waiter and propagates to a delegate;
interrupted `get()` clears the interrupt flag without cancelling the future. Direct parking preserves that flag.

Current results and retained logs are in [future-evidence](future-evidence/). The new gates have been prepared
in the private repository's CI matrix but have only been executed locally on Windows in this continuation.
Earlier Linux results in the class-library report apply to the earlier source revision, not these additions.

## Restricted library and Guava policy

The optional class library now supplies the five classic `Future` methods, `TimeoutException`, and `LockSupport`.
The future implementation remains Guava 33.8.0's own code. The compiler policy selects its existing
`AtomicReferenceFieldUpdaterAtomicHelper`, retaining the actual volatile fields used by the updaters.
It does not replace Guava's future state machine with a mock or a custom future.

This profile fixes Guava's optional `guava.concurrent.generate_cancellation_cause` setting to its normal default,
`false`. The setting cannot be overridden at runtime here. TeaVM's generic system-property initialization
otherwise reaches home/temp directory and filesystem canonicalization APIs; those remain excluded from this
capability-restricted experiment. No filesystem stubs or host directory grants were added.

Parking uses a one-permit-per-thread state and one-millisecond cooperative sleeps. `unpark` releases the target
without accumulating permits; timed parks, blocker cleanup and interrupt preservation are implemented.
There is one host thread: this does not establish shared-memory atomic semantics, OS-thread compatibility,
fair scheduling, nanosecond timing precision or production throughput. Unused permits can retain thread entries
until consumed; long-lived scheduler/resource cleanup is not qualified by these short probes.
The newer `Future.state`, `resultNow` and `exceptionNow` defaults are not supplied. Unimplemented APIs remain
compiler failures. Previously documented lock contention/condition limitations still apply.

## Compiler backport

Released TeaVM 0.16's coroutine transformation moves entry-block instructions into a new block, then uses
that new block's index against liveness data computed before the move. This can throw an index exception
while compiling Guava's cancellation constructor. Upstream already maps that block back to entry index zero:
[pinned upstream source](https://github.com/konsoletyper/teavm/blob/5e8f489fa49676ca166bd98625ac8a65dc44c883/core/src/main/java/org/teavm/backend/lowlevel/transform/CoroutineTransformation.java).

`scripts/build_teavm_fix.py` checks the SHA-256 of the published 0.16 binary and source archives, applies that
small mapping fix, compiles the affected class and its nested classes, and assembles a separately versioned jar.
The experiment installs `org.teavm:teavm-core:0.16.0-guicedee-wasi-1` only into its isolated local repository.
The explicit `compiler-fix` profile uses that version as a plugin dependency. Published 0.16 artifacts remain
unchanged. `result.json` records the input/output hashes and upstream source reference.

The `c-future` gate deliberately retains the released compiler; `c-future-patched` is the separate comparison.
No whole upstream snapshot, unrelated compiler changes or default Maven plugin upgrades were introduced.
An additional compiler failure was encountered with captured lambda state used in an exception handler after
suspension. The probe uses named `Runnable` state objects and explicitly tests exception propagation after
suspension; arbitrary captured-lambda exception handlers are not qualified by this result.

## Remaining Guice blockers

The current Guice graph reports generic superclass/interface metadata, annotated types/parameters,
reflection `Parameter` objects, annotation default values, and `ConcurrentHashMap.newKeySet`.
The 17-to-11 change is a diagnostic count, not a compatibility percentage. Actual Guice execution has not passed.
The separate compatibility profile still rejects interception, while the original full Guice/AOP gate is retained.

The next substantial gate is faithful reflection metadata, including generic inheritance, qualifier and nullability
annotations, constructor/method parameters and annotation defaults. Empty metadata would invalidate the test.
Only after actual Guice construction, providers, scopes and failure behavior execute should the work advance to
a WASI HTTP/component adapter and GuicedEE lifecycle isolation from Vert.x.

## Reproduce

```text
python scripts/run_probe.py jvm
python scripts/run_probe.py c-parking
python scripts/run_probe.py c-future
python scripts/run_probe.py c-future-patched
python scripts/run_probe.py c-guice-classlib
python scripts/run_probe.py c-concurrency
python scripts/run_probe.py c-reflection
```

Each gate independently returns nonzero on failure; CI does not turn expected compiler failures into successes.
No deployment, release publication or production framework changes were performed.

Contract references: [JDK 25 LockSupport](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/locks/LockSupport.html)
and [JDK 25 Future](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/Future.html).
