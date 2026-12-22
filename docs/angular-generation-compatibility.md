# Angular component generation in WASI

Local experiment, 2026-11-16. No deployment, publication or website change.
The full Bootstrap plugin run remains deferred.

## Executed result: PASS

| Check | Result |
| --- | --- |
| Actual HTTP -> injected DTO client -> Angular component generator | PASS on JVM and WASI; five verified requests per runtime |
| Generated TypeScript, HTML and SCSS | 12/12 byte-identical JVM/WASI comparisons, including recovery after malformed JSON |
| Host TypeScript and production Angular AOT | PASS for JVM alpha and WASI alpha, beta and empty cases |
| Chromium interaction, lifecycle, CSS and cleanup | 4/4 cases pass; no browser errors |
| Invalid TypeScript and invalid template controls | Both rejected by their respective compilers |
| Compiler/runtime regression controls | Repaired annotation layout, monitor GC and array GC pass; corresponding unrepaired comparisons fail |
| Existing JVM tests | 24 passed |

The JVM and WASI alpha cases also produce identical host build output hashes,
including the production JavaScript bundle. The successful WASI execution runs
through thirteen garbage collections; its repaired class-root list contains all
24,227 expected classes. This result required the isolated compiler/runtime
repairs described below, not just a new application dependency.

Saved [qualification and hashes](angular-generation-evidence/qualification.json),
[generation result](angular-generation-evidence/render/result.json),
[host result](angular-generation-evidence/host/result.json) and
[browser screenshot](angular-generation-evidence/host/wasi-alpha.png) retain the
evidence. The generated component is available as
[TypeScript](angular-generation-evidence/render/wasi-alpha.ts),
[HTML](angular-generation-evidence/render/wasi-alpha.html) and
[SCSS](angular-generation-evidence/render/wasi-alpha.scss).

The experimental, unoptimized WASI component is 70,412,782 bytes, SHA-256
`71247975ee2a88859c2a57aadd3864828800c375a368f5ceddbf79a683aacf39`.
Size/performance optimization and production readiness are not established.
Native compilation and execution were retried after the successful Java-to-C
translation, with unchanged Java inputs verified and previous failures retained.
The qualification record distinguishes those reused inputs from the final native
preparation and separately added regression probes.

## Boundary being tested

```text
Actual HTTP DTO response
  -> injected Guice / Jackson 3 client
  -> real JWebMP Angular component
  -> ConfigureImportReferences + TypeScriptCodeGenerator in JVM/WASI
  -> emitted .ts + .html + .scss files
  -> TypeScript checker + Angular production AOT on the host
  -> real Chromium: initialize, click, render, destroy
```

This executes JWebMP's actual component generator and Angular configuration hook.
The probe does not replace their emitted TypeScript or Angular decorators with a
handwritten component. The host supplies a small, clearly separate project shell
(`angular-render/host/`), including `main.ts`, package/CLI configuration and index
HTML. The generated component, template and stylesheet are copied unchanged.

**This does not run the complete `TypeScriptCompiler.compileApp()` orchestrator
in WASI.** That method also discovers applications/components using ClassGraph,
scaffolds projects, processes dependencies/assets/routes, writes files and invokes
toolchain preflight. This first probe qualifies its component-generation stage.
Node, npm, TypeScript and Angular AOT execute on the host, as requested.

## Workload and verification

`AngularInventory` is a real `DivSimple` implementing `INgComponent`, with
`@NgComponent`, `@NgField`, `@NgMethod`, `@NgOnInit` and `@NgOnDestroy`. It contains
an Angular click binding and interpolation alongside inventory data fetched by the
injected client. JWebMP renders the template and typed CSS; its real Angular hook
collects annotations and builds `AngularConfiguration`, and its real
`TypeScriptCodeGenerator` produces the component class. DTOs are fetched during
generation and become template content; a browser-side Angular REST service is
outside this first probe. Escaping checks cover the fixture's Unicode and
HTML-like text. They do not establish safety for arbitrary untrusted values
containing Angular template expressions.

Each runtime makes five server-observed, nonce-verified GET requests: original
data, changed data, an empty list, malformed JSON and successful recovery. The
gate compares twelve outputs: TypeScript, HTML and SCSS for four cases. It also
checks provider identity, output caching/regeneration, text escaping, component
destruction, thread-local cleanup and transport-resource cleanup.

The host uses strict npm peer resolution, `tsc --noEmit`, and an explicit
production Angular AOT build with `strictTemplates: true`. Invalid TypeScript and
an invalid template binding are separate negative controls; both must fail. The
original generated files are restored byte for byte after these controls.

Chromium tests the actual built bundles over loopback. It verifies that the
generated initialization hook changes the counter to 1, two button clicks change
it to 3, DTO names/quantities and empty-state content appear, typed CSS applies,
the destruction hook runs once, component DOM is released, and no browser errors
occur. Browser, HTTP server and fixture resources are closed afterwards.

The host versions are Node 24.22.1, Angular framework/compiler 22.2.6, Angular
CLI/build 22.2.7, TypeScript 6.0.3, RxJS 7.8.2 and tslib 2.9.1, pinned in the
checked-in npm lockfile. TypeScript 6 is selected because Angular 22 requires
`>=6.0.0 <6.1.0`; the newer TypeScript major is outside that supported range.
See [Angular's compatibility table](https://angular.dev/reference/versions) and
[AOT compiler documentation](https://angular.dev/tools/cli/aot-compiler).

## Experimental platform profile

The JVM retains the complete generated module path and the stock JWebMP and
Jackson 3 artifacts. Both runtimes use an explicit component registry and disable
classpath-wide global annotation discovery before `AnnotationHelper` initializes.
The probe supplies no global annotations. Angular's actual
`ConfigureImportReferences` lifecycle provider runs on both runtimes; the catalog
check rejects unexpected providers. Class/interface annotation traversal and the
configuration/rendering algorithms remain the plugin implementations.

The WASI-only opt-in `guicedee.wasi.angular.components` profile adds these platform
adaptations:

- Resolve the annotation helper through the explicit Guice injector.
- Instantiate the registered Angular lifecycle provider without JVM scanning.
- Fail explicitly if the excluded global-discovery callback is reached.
- Use a console logger instead of JVM Log4j provider/OSGi discovery. Error/fatal
  records fail the output gate. This is not a qualification of Log4j appenders,
  formatting, asynchronous logging or configuration.
- Retain real Angular annotation interfaces used by reflective repeatable-annotation
  lookup. Synthetic TeaVM annotation carriers are excluded: exposing their native
  pointer constructors through Java reflection produces invalid C metadata.
- Provide the missing copy-on-write set with snapshot iteration for the
  single-threaded WASI profile. The probe checks duplicate/null handling, mutation,
  snapshot stability and prohibited iterator removal. This does not qualify the
  complete JDK spliterator or concurrent/reentrant mutation contracts.
- Bridge class-directory lookup and the `File` relative-path overload to portable
  operations. Cross-component import/path generation is not qualified by this
  single-component workload.

The generator package is internal to the Angular JPMS module; this experiment
uses a narrow `--add-exports` for that package on compilation and JVM execution.
Published module names and production plugin sources are unchanged.

The Angular profile uses experimental TeaVM compiler revision 5. Revision 4's
native annotation layout considers interface getter dependencies, but reflection
can retain only the concrete getter. Revision 5 also considers that concrete
accessor when selecting fields, using the same selection for structures and
initializers. A reduced probe reads string, integer and boolean annotation values
exclusively through reflection: revision 4 fails C compilation with missing fields;
revision 5 compiles and executes successfully in Wasmtime. This isolated compiler
repair is not an upstream release. Existing rendering profiles remain on revision 4.

TeaVM also omits the implementor header when its C intrinsic emits an annotation
array's factory address. The Angular C preparation includes generated annotation
implementor headers before the C units, after the original feature macros. This
declares existing functions and leaves their bodies unchanged. Separate checks of
`TsDependencies` and `TsDevDependencies` fail without the declarations and pass
with them. The native stage was retried using the completed Java-to-C output;
the saved evidence retains the earlier failure and verifies unchanged Java inputs.

Four project-filesystem helpers remain reachable in shared generator code. This
stdout-only profile links explicit abort guards for working-directory lookup,
file/directory queries and directory creation. Each guard has a separate WASI
negative control. This grants no filesystem capability; successful component
generation requires that none of these guarded operations execute.

The larger Angular workload also exposed a defect in the earlier experimental
deep-vtable metadata repair: its whole-header assignment clears native `next`
links after `teavm_initClasses()` builds the GC class-root list. Cached Java
`Class` objects can consequently be collected, producing invalid class references.
The Angular preparation rebuilds and checks that entire list after
native class initialization, before Java initialization begins. Startup reports
the before/after/expected root counts, and collection logging makes GC activity
visible. The initial heap remains 4 MiB, with the existing 128 MiB maximum.

A separate C-runtime GC gap omits monitor references packed into object headers.
The experimental preparation traces those references and rewrites them during
relocation, for both objects and arrays, while preserving the existing write
barriers and young-generation tracking. `c-monitor-gc` forces collection while
recursively holding object, reference-array and primitive-array monitors, checking
notification ownership and stable identity hashes. The comparison gate without
this repair fails with an illegal-monitor-state error on its first collection;
the repaired gate passes all nine forced collections.

Compaction then exposed a wasm32 alignment mismatch: allocation/GC permit
four-byte object starts, while generated C accesses long/double array data using
absolute eight-byte alignment. The Angular profile consistently rounds object
metadata sizes, heap allocations and array compaction sizes to eight bytes.
`c-array-gc` preserves long/double values, signed zero, subnormals and decimal
formatting tables through twelve forced collections; its comparison without
the alignment repair fails on the first collection. These GC repairs remain
experimental and opt-in; they do not qualify every TeaVM runtime workload.

The execution harness captures stderr separately before appending diagnostics to
the log, preventing GC diagnostics from interleaving with base64 output frames.

The exact local Angular and TypeScript-client source archives match all 73 and
172 Java source files respectively, and their binaries match the clean source
checkouts' target JARs. See
[`source-provenance.json`](../angular-render/source-provenance.json) and the local
artifact hash lock. The original experiment's mixed Guice 2.5.1 / GuicedEE 2.6.0
dependency baseline is retained.

## Reproduce

```powershell
python scripts/prepare_render_inputs.py --lock angular-render/local-inputs.lock.json --source-repository C:/Users/GedMarc/.m2/repository
python scripts/run_probe.py c-angular-render
python scripts/check_angular_host.py
# Focused compiler regression and expected-failure comparison:
python scripts/run_probe.py c-reflective-annotation
python scripts/run_probe.py c-reflective-annotation-legacy
python scripts/run_probe.py c-monitor-gc
python scripts/run_probe.py c-monitor-gc-legacy
python scripts/run_probe.py c-array-gc
python scripts/run_probe.py c-array-gc-legacy
```

The browser step requires Python Playwright and its Chromium installation. npm
installs only into the experiment's host-test workspace. Evidence is under
`target/evidence/c-angular-render/` and `target/evidence/angular-host/`.

The result does not qualify classpath scanning, full project generation,
arbitrary Angular services/routes/plugins, STOMP/WebSockets, SSR/hydration,
Angular compilation inside WASI, or a production GuicedEE server.
