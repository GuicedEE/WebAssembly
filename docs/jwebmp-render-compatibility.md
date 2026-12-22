# Real JWebMP rendering comparison

Local experiment, 2026-11-16. Nothing is deployed or published.

**PASS: all eight rendered HTML/CSS outputs match the JVM byte for byte.** Each
runtime completed five real HTTP requests. The WASI component is **60,276,437 bytes**
with SHA-256 `40186f69291bdb940d8cf6549d7cd72b2d77562c98f12d76af0220c132f7cfa8`.
The execution step took 6.144 seconds including Wasmtime startup/compilation; this is
an acceptance-test timing, not a rendering benchmark. The unoptimized artifact and
generated reflection metadata need size/build-time work before production evaluation.

| Output | HTML | CSS |
| --- | --- | --- |
| Original DTO list, Unicode and escaped script-like text | Exact match | Exact match |
| Changed DTO list | Exact match | Exact match |
| Empty DTO list | Exact match | Exact match |
| Recovery after malformed JSON | Exact match | Exact match |

The [machine-readable result](jwebmp-render-evidence/result.json) records request
counts, both hashes for each comparison, full JVM module-path hashes, compiler and
artifact hashes, and source inputs. Raw outputs and both HTTP captures are beside it.
Open [the saved WASI HTML/CSS preview](jwebmp-render-evidence/inventory-preview.html)
to view the inventory component locally.

The root's 24 JVM tests pass, as do the compiler-storage, deep-reflection, coroutine,
typed-compiler, metadata and annotation regression gates. The legacy deep-reflection
and dense-storage controls fail as expected.
The final compiler also passes the complete **150-request typed HTTP regression**,
including both expected resource-exhaustion leak controls at host limits of 64.
All positive WASI regression snapshots use the same compiler SHA-256 as this renderer;
see [the validation summary](jwebmp-render-evidence/validation-summary.json).

## Workload

`render/` contains one application shared by JVM and WASI. Actual Guice constructs
`RenderingApplication`, injects a named singleton `WasiRestClient<Void, List<Item>>`
and its `Provider`, and injects `InventoryRenderer`. The client decodes real HTTP
responses with Jackson 3. The renderer creates real JWebMP `DivSimple`, `H2` and
`Paragraph` components and uses JWebMP's typed background, font and padding APIs.
`renderCss(0)` and `toString(true)` produce the outputs; there is no substitute
HTML/CSS renderer or precomputed response.

Each runtime makes five server-observed GET requests: two versions of inventory,
an empty collection, malformed JSON, then the original inventory again. The gate
checks changed data, null-name fallback, Unicode, script-like text escaping,
component IDs, CSS properties, repeated rendering, recovery after decoding failure,
component destruction, and HTTP resource accounting. The HTTP fixture verifies the
method, URL, empty request body, Accept header and per-run nonce. Fixture threads
and sockets are closed before the gate completes.

The eight HTML/CSS outputs (alpha, beta, empty and recovery) are compared as exact
UTF-8 bytes, without sorting CSS or normalizing markup. An independent HTML parser
also checks the DTO text and rejects executable script markup. The application
escapes untrusted text with Apache Commons Text before passing it to JWebMP's raw
text API.

## Inputs and boundaries

- Actual `com.jwebmp:jwebmp-core` and `jwebmp-client` **2.0.3-SNAPSHOT** local jars.
  `render/local-inputs.lock.json` pins the local dependency closure by SHA-256.
  These are local build inputs, not a claim of Maven Central publication. The core
  and client jars match their DevSuite target jars; all 658 archived Java sources
  match the clean checkouts. See `jwebmp-render-evidence/local-source-provenance.json`.
- The JVM uses stock Jackson **3.3.0**, the unmodified JWebMP jars, and the **entire
  generated dependency module path**. Jackson 2 core/databind are excluded; the
  shared Jackson annotations artifact is retained.
- WASI uses the existing isolated Jackson **3.3.0-guicedee-wasi-1** profile, actual
  GuicedEE Guice **2.5.1**, and GuicedEE **2.6.0** dependencies brought by JWebMP.
  This is the experiment's mixed dependency graph, not a validated 2.6.0 BOM release.
- TeaVM **0.16.0**, compiler repair revision **4**, wasi-sdk **34**, `-O0`, a 4 MiB
  guest stack, the pinned Preview 1 component adapter, and Wasmtime **50.0.1** with
  `wasi:http`, exceptions, a watchdog, and resource/handle limits of **64**.
- The shared typed client has a small `HttpTransport` interface. JVM uses the JDK
  HTTP client; WASI uses the previously tested native `wasi:http` bridge. This still
  qualifies the experimental synchronous client, not the production Vert.x/Mutiny
  REST-client artifact.

## Additional compatibility work

JWebMP's rendering code and dependency jars remain unchanged. The opt-in
`guicedee.wasi.render.platform` compiler extension handles two platform boundaries:

1. GuicedEE lifecycle-hook loaders accept an explicitly empty provider set and
   reject non-empty loaders. Full `IGuiceContext` bootstrap/lookups fail explicitly;
   application injection uses actual Guice with explicit bindings. The JVM uses
   the existing empty hook cache and checks that the selected hooks have no providers.
2. The constructor's temporary UUID-based component ID is replaced by a process-local
   increasing ID. Every rendered component receives an explicit deterministic ID
   before rendering. Random IDs, shared-memory concurrency and non-empty lifecycle
   hooks are not qualified by this workload.

The reflection profile retains the application injection constructors/provider
method and CSS implementation fields used by JWebMP's real CSS factory. Existing
generic metadata support includes the new application package.

Without the platform profile, the compiler reaches unsupported scanning/logging/
service-loader APIs; `stock-compile.log` preserves that failure. With those boundaries
adapted, compiler revision 3 exhausted an 8 GiB heap in `PhiUpdater`. Revision 4
replaces its dense block-by-variable phi lookup tables with sparse per-block maps
and insertion-index lists. It preserves the previous coroutine and C-generation
repairs. `verify_phi_storage.py` compares exact branch/loop SSA output against stock
TeaVM and runs a sparse 3,000-block/12,000-variable graph under 128 MiB: the dense
control must run out of memory and the sparse version must succeed.

Revision 4 also retains redundant copies in methods above 8,192 variables, skipping
an expensive optional coalescing pass while preserving register allocation. Small
and large copy-chain checks verify the resulting values. Generated metadata makes
this render probe considerably heavier to compile than a minimal application.

A second runtime failure exposed a C storage-lifetime bug: for inheritance deeper
than nine classes, TeaVM's nonincremental vtable startup code retained pointers to
block-scope compound literals. Revision 4 emits the class header and its referenced
reflection/interface metadata at file scope, then copies the header into the vtable.
`c-deep-reflection-legacy` reproduces the failure with two deep generic classes;
`c-deep-reflection` checks stable annotations/type parameters with the repair.
The original renderer trap is retained in `stack-metadata-runtime.log`.

## Reproduce

Use JDK 25, Python and the experiment's isolated Maven repository. If the locked local
artifacts are not present, supply a repository containing those exact builds:

```text
python scripts/prepare_render_inputs.py --source-repository PATH_TO_LOCAL_MAVEN_REPOSITORY
python scripts/run_probe.py c-jwebmp-render
python scripts/verify_phi_storage.py
python scripts/run_probe.py c-deep-reflection
python scripts/run_probe.py c-deep-reflection-legacy
python scripts/run_probe.py c-coroutine-patched --compiler-revision 4
python scripts/run_probe.py c-typed-compiler --compiler-revision 4
python scripts/run_probe.py c-typed-http --compiler-revision 4
```

`c-deep-reflection-legacy` intentionally returns nonzero; it is the failure control.

The render gate builds and tests the root module, runs the JVM workload, builds the
isolated WASI profiles, compiles and validates the component, executes actual HTTP,
then compares outputs. A mismatch, missing marker, missing request, build failure
or timeout fails the gate. Current evidence lives in `target/evidence/c-jwebmp-render/`;
the checked-in evidence snapshot is under `docs/jwebmp-render-evidence/`.

This workload does not establish Angular source generation/npm compilation, browser
Wasm, inbound HTTP serving, full GuicedEE bootstrap, arbitrary JWebMP plugins,
JavaScript/events, filesystem output, TLS or production support. The rendered
HTML/CSS is emitted by a WASI command; a host would still serve it to a browser.
