# Reflection metadata continuation

Historical metadata milestone. The later [coroutine repair and injection continuation](coroutine-compatibility.md)
repairs this compiler blocker and runs real constructor injection in standalone Wasmtime. The results below
remain evidence for the earlier source revision.

The separate `metadata-compat` profile adds compile-time metadata extraction for the missing Guice reflection APIs.
Runtime values come from the actual input classes, including generic signatures, runtime type annotations, parameter
attributes and annotation defaults. It does not return empty annotations to make Guice compile.

## Results on Windows (2026-11-15)

| Gate | Result |
| --- | --- |
| `jvm` | PASS: 11 tests, zero failures, errors or skips |
| `c-metadata` | PASS: generic inheritance, real Guice type capture and explicit unavailable-metadata rejection |
| `c-annotations` | PASS: type-use/repeatable annotations, parameter metadata, annotated bounds and defaults |
| `c-keyset` | PASS: backed insertion, traversal/removal, null and capacity checks |
| `c-guice-metadata` | FAIL: zero missing-API diagnostics, then an assertion in the coroutine compiler |
| `c-future-patched` | PASS: real Guava future regression, including suspended waiters and interruption |
| `c-concurrency` | PASS: queue/atomic/lock regression and deliberate unsupported-operation checks |
| `c-reflection` | PASS: constructor/method invocation, declaration annotations and generic fields |

These runs use Java 25, published GuicedEE Guice 2.5.1, Guava 33.8.0-jre, TeaVM 0.16.0 with the separate
`0.16.0-guicedee-wasi-1` coroutine backport, wasi-sdk 34 and Wasmtime 50.0.1. New metadata gates have not run on
Linux CI. No HTTP component or deployment was attempted.

The full injector fails while transforming `com.google.inject.gee.InjectionPoint.forMember`:

```text
java.lang.AssertionError: Variable used before definition: @parameterAnnotationsPerParameter at $121
  at org.teavm.model.util.PhiUpdater.use
  at org.teavm.model.util.PhiUpdater.updatePhis
  at org.teavm.backend.lowlevel.transform.CoroutineTransformation.apply
```

The earlier entry-block backport fixes the real future probe but does not fix this separate failure. The
[compiler log](metadata-evidence/c-guice-metadata-compiler-failure.log) preserves the generated intermediate
program and stack trace. No injector Wasm artifact or success marker was produced. Zero missing-API diagnostics
means the dependency checker advanced; it does not prove that every runtime path is supported.

The next compiler task is to reduce this resumed-control-flow case and verify variable restoration/SSA repair,
then rerun the unchanged constructor-injection probe. Existing Guice assertion checks remain enabled.

## Behavior under test

- `c-metadata`: generic superclass and interfaces, preserved interface order, nested parameterized owners,
  wildcard/array shapes, bounded variables, equality/hash compatibility with TeaVM's existing reflective types,
  primitive/void/array boundary contracts, and real Guice `TypeLiteral<List<String>>` capture. Missing metadata for compiler-generated classes is explicitly
  rejected in its separate WASI-only limits check.
- `c-annotations`: type-use annotations on inheritance, fields, nested type arguments and arrays; repeatable
  annotations; parameter declaration annotations separately from type-use annotations; names, modifiers and varargs;
  recursive annotated bounds; annotation equality/hash; scalar, class, enum, nested-annotation and array defaults.
  A 64-bit annotation value checks that the compile-time representation preserves every bit. Returned annotation,
  parameter-type and default-value arrays are not shared mutable metadata.
- `c-keyset`: `ConcurrentHashMap.newKeySet` uses a real backing map, rejects nulls and invalid capacities, preserves
  mapped values, and supports iterator removal with weakly consistent snapshot traversal in the cooperative profile.
- `c-guice-metadata`: the original real Guice constructor-injection gate with the metadata extension. The older
  `c-guice-classlib` comparison retains its missing-API failure. The original interception gate is also retained.

All supported-behavior probes execute the same Java assertions on the JVM. Only the WASI-specific unsupported-case
check is separate. These remain standalone command modules, not HTTP components.

## Input isolation and explicit registration

Compiler plugins can have their own Guice and Guava versions. Metadata extraction therefore uses a dedicated loader
whose only parent is the JDK platform loader, and whose application/library bytes come from TeaVM's actual input
resource provider. Class initialization is not requested during class loading. The compiler records SHA-256 values
for selected Guice/Guava classes; they are compared with class entries in the isolated Maven input jars.

The JDK supplies host reflection definitions for platform types. Only signatures representable by the target class
library are emitted. JDK private fields and methods are not imported wholesale into the WASI implementation.
An unsupported signature fails explicitly when requested, rather than reporting a partially erased or annotation-free
result. This is a restricted reflection profile, not a full Java 25 reflection implementation.

Member metadata follows the existing explicit application registration in `ProbeReflectionPolicy`:
`com.guicedee.wasi.experiment.*`. The two already-registered Guava future field holders are also eligible for field
metadata. Extending this to another application requires registering its reflectable members and metadata together.
Unregistered members are rejected when requested. General dynamic class loading is not supported.

## Semantic repairs and compiler boundaries

The extension also repairs defects exposed by the probes:

- Constructor names use the declaring class's binary name.
- Generic reflection implementations compare through their public type interfaces and use the specified hash
  formulas, so equivalent emitted and native types can work as keys.
- Parameterized static nested types retain their declaring owner when TeaVM's parsed signature omits an explicit
  owner node.
- Generated annotation implementations receive member-based equality and hashing. Array-valued members return
  independent arrays; equality includes their contents.
- TeaVM 0.16's meta instrumentation has a malformed descriptor for captured `long` constants. The generator emits
  their high and low 32-bit words and reconstructs the original value without changing it.

Unsupported metadata specializations are omitted from the generated dispatch. Successful results carry their
declaring class name and payload, so the runtime can distinguish a valid null result from an unavailable case
and detect an incorrectly selected specialization. This also handles TeaVM's unconditional single-case dispatch.
Primitive, void and array superclass/interface contracts are handled directly; they do not rely on TeaVM's
primitive-name dispatch. The earlier throw-per-class version caused excessive compiler register-allocation work
and was discarded. Metadata compilation now has a 4 GiB Java heap bound.

The previously documented coroutine backport remains a separate local artifact. No published TeaVM jar is modified.
No production GuicedEE source or default Maven plugin version was changed.

This profile has one cooperative host thread. The key-set adapter does not establish shared-memory concurrency or
full `ConcurrentHashMap` API coverage. Annotation receiver/return/exception APIs and the full JDK reflection surface
are not claimed. Interception remains unsupported in the reflection-only Guice profile.

## Reproduce

```text
python scripts/run_probe.py jvm
python scripts/run_probe.py c-metadata
python scripts/run_probe.py c-annotations
python scripts/run_probe.py c-keyset
python scripts/run_probe.py c-guice-metadata
```

Detailed logs are under `target/evidence/<probe>`; immutable result snapshots for this continuation are under
`docs/metadata-evidence`. [The source manifest](metadata-evidence/source-inputs.json) records the uncommitted
input hashes and verifies the compiler's selected Guice/Guava class hashes against their isolated input jars.
New CI jobs are prepared locally. Linux CI, WASI HTTP, Vert.x lifecycle isolation and
production deployment are separate gates.

References: [TeaVM compile-time metaprogramming](https://teavm.org/docs/runtime/metaprogramming.html) and
[JDK 25 AnnotatedType contract](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/lang/reflect/AnnotatedType.html).
