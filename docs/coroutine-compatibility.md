# Coroutine compiler and Guice injection continuation

Historical constructor-injection milestone. The subsequent [providers and scopes continuation](scopes-compatibility.md)
adds passing request lifecycle and failure-recovery checks. Results and snapshots below remain evidence for this milestone.

This continuation repairs the TeaVM coroutine failure recorded in the
[metadata milestone](metadata-compatibility.md). Work remains isolated in this experiment; no production
GuicedEE source or deployment is involved.

**Real Guice constructor injection now passes in standalone Wasmtime.** `Guice.createInjector()` constructs
the injector, `getInstance(Service.class)` resolves the service and its dependency, and the unchanged
`verify()` assertion returns `WASI_GUICE_MINIMAL_OK constructor`. This uses published GuicedEE Guice 2.5.1,
Guava 33.8.0-jre, Java 25, TeaVM 0.16.0 with local compiler revision 2, wasi-sdk 34 and Wasmtime 50.0.1.

The successful functional artifact is 11,723,826 bytes (about 11.18 MiB), compiled at `-O0` with a 4 MiB C
stack. It is a WASI command module with no JavaScript host. No WASI HTTP component, full GuicedEE bootstrap,
interception, optimized build, Linux CI run or deployment is established by this result.

## Windows results (2026-11-15)

| Gate | Observed result |
| --- | --- |
| `jvm` | PASS: 13 tests, zero failures, errors or skips |
| `c-guice-metadata` | PASS: injector creation and constructor injection with revision 2 |
| `c-coroutine` | FAIL as expected: revision 1 loses the parameter array after resumption and throws `NullPointerException` |
| `c-coroutine-patched` | PASS: the same loop, suspensions and exception handler preserve values and ordering |
| `c-reflection` | PASS: construction/invocation, annotations, generics, seven primitive parsers, target-exception wrapping and arity validation |
| `c-metadata` | PASS: generic metadata, real Guice type capture, erased collection class names, member-class modifiers and unavailable-metadata rejection |
| `c-properties` | PASS: properties, default paths and a second Wasmtime execution with explicit guest path environment values |
| `c-annotations` | PASS: type-use/repeatable annotations, parameters, bounds and defaults |
| `c-keyset` | PASS: backed insertion, iteration/removal, null and capacity behavior |
| `c-future-patched` | PASS: real Guava futures, including suspended waiters, timeouts and interruption |
| `c-concurrency` | PASS: queue, identity CAS, retry, cooperative ownership and unsupported-operation rejection |
| `c-runtime` | PASS: heap/GC, independent array cloning and timer |
| `c-parking` | PASS: permits, blocker tracking, timed parking, unpark and interruption |

That is 11 passing WASI gates plus the deliberately failing earlier-compiler comparison. The runner returns
nonzero for that comparison; it is not relabelled as a successful runtime. CI definitions are prepared locally,
but these continuation results are local Windows evidence.

The [source manifest](coroutine-evidence/source-inputs.json) records 65 source/build input hashes, verifies
12 Wasm artifact checksums and checks the selected Guice/Guava class bytes against the isolated input jars.
[The injection result](coroutine-evidence/c-guice-metadata-result.json) and
[runtime output](coroutine-evidence/c-guice-metadata-stdout.txt) retain the actual build and execution outcome.
The evidence directory also contains both compiler manifests and the exact [compiler source patch](coroutine-evidence/compiler-coroutine.patch).

## Compiler repair

TeaVM splits suspendable calls into save/restore paths and then duplicates blocks to make irreducible control
flow reducible. The splitting step introduces multiple definitions of variables, including values restored
from the fiber stack. Cloning those blocks before restoring static single assignment (SSA) form loses the
definition relationships on resumed paths through loops and exception handlers.

The local revision `0.16.0-guicedee-wasi-2` runs `PhiUpdater` before that cloning step, only when the graph is
irreducible. The existing final SSA repair remains in place to reconcile the cloned definitions. This keeps
Guice's code, exception handling and the compiler's assertions intact.

Revision 2 includes the earlier upstream entry-block liveness backport. The new ordering repair is a local
experiment change; it is not represented as an upstream release or accepted upstream patch. Both revisions
are built from checksum-verified TeaVM 0.16.0 inputs under distinct Maven versions. Published artifacts are
never overwritten. `scripts/build_teavm_fix.py --revision 1` reproduces the earlier compiler artifact.

## Reduced runtime regression

`CoroutineProbe` loops over readers and separate parameter arrays, suspends in the reader and caller, and
also suspends inside an exception handler before continuing the loop. Its output must preserve the correct
array values and order across every resumption.

- `c-coroutine` uses revision 1: it compiles, then fails with a null parameter on resumption in Wasmtime.
- `c-coroutine-patched` uses revision 2: the same Java source completes with the expected output.

This is a runtime state-preservation regression, in addition to the original full Guice compiler assertion.
The original `GuiceMinimalProbe.verify()` assertion remains the acceptance gate for constructor injection.
Its `main` now prints caught exception details before rethrowing, so failures retain their original Java stack.

## Bounded metadata generation

The first successful SSA repair exposed excessive memory demand from a metadata dispatch covering thousands
of unrelated compiler/runtime classes. Hierarchy metadata now follows an explicit closed-world registration:
the experiment application package, `com.google.inject.*`, `java.lang.*` and `java.util.*`. Existing target-type
representability checks still apply. Unknown hierarchies fail explicitly when requested; they do not return
erased or empty metadata. Reflective member registration remains narrower, as documented in the metadata report.

The compiler retains its 4 GiB Java heap bound. Applications with other reflectable hierarchy types must
register and qualify them. This experiment does not establish arbitrary Java reflection support.

The generated C also exposed Guava catch sites for `RejectedExecutionException`, absent from TeaVM's class
library. The optional class library supplies the standard exception constructors and inheritance; rejection
handlers remain in the compiled program.

Runtime bring-up also exposed class-name metadata lost through Guava's erased collection/array paths. The
metadata extension retains binary names for linked classes without opening their members or permitting
dynamic lookup. The generic metadata probe exercises that collection path.

TeaVM's parser also records an inner class's declaring class but ignores its `InnerClasses` access flags.
That makes Guice reject a static nested service as a non-static inner class. For registered application and
Guice member classes, the metadata extension restores static/visibility flags from the actual compiler input.
The regression checks public/private static members and protected/package/non-static members; it does not
mark every inner class static or bypass Guice's validation. Host-JDK flags are not copied onto substituted types.

Guice registers its built-in converters by reflection, so the profile explicitly retains the seven primitive
wrapper `parseX(String)` methods and its internal annotation-format detection method. The reflection probe
checks invocation, primitive boxing and propagation of a parser failure through `InvocationTargetException`.
TeaVM's low-level reflective call was unmanaged and let target exceptions escape. The compatibility extension
makes that call managed and wraps only target invocation failures, for methods and constructors. Argument
validation remains outside the wrapper; the regression verifies that invalid arity still throws
`IllegalArgumentException` directly.

Java system-property initialization also references platform home/temp-directory functions. The WASI adapter
reads explicitly supplied guest `HOME` and `TMPDIR` environment values, with logical defaults `/` and `/tmp`.
These strings do not grant filesystem capabilities or assert that directories exist. The non-Windows path
behavior follows TeaVM's existing `CFileSystem` contract; actual file-operation symbols remain excluded.
`c-properties` verifies initialization, overrides/clearing, defaults and explicitly configured guest paths.

The full injector uses C optimization `-O0` and a 4 MiB C stack during functional bring-up. The default C stack
faulted during Guice's annotation-format regex initialization. Focused probes retain `-O1`.
No production performance or optimized full-injector result is claimed from that functional build.

## Reproduce

```text
python scripts/run_probe.py jvm
python scripts/run_probe.py c-coroutine
python scripts/run_probe.py c-coroutine-patched
python scripts/run_probe.py c-properties
python scripts/run_probe.py c-guice-metadata
```

The comparison gate deliberately returns a failure. Logs are under `target/evidence/<probe>`. Final source
hashes, result snapshots and runtime output are retained under `docs/coroutine-evidence`.
