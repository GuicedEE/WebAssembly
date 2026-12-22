# JWebMP Bootstrap component experiment

Local experiment, 2026-11-16. No deployment, publication, push or website change.

**Rendering parity: PASS. Browser qualification: PARTIAL, with the browser gate
correctly returning FAIL for badge and collapse compatibility.** All eight
HTML/CSS outputs match byte for byte. Each runtime completed five real HTTP
requests, including malformed-JSON recovery. The actual WASI artifact is
62,103,617 bytes, SHA-256
`4d556677713dc3edd1eaf9fab700cb78229b7f9657004c4a1df8567b3a2e6a1c`.

| Check | JVM | WASI |
| --- | --- | --- |
| Injected DTO client, rendering, recovery and cleanup | PASS | PASS |
| HTML/CSS parity, original / changed / empty / recovery | 8 exact matches | 8 exact matches |
| Desktop grid, mobile stacking, cards and buttons | PASS | PASS |
| Disabled button, typed CSS, escaping and overflow | PASS | PASS |
| Badge color and pill shape with Bootstrap 5.3.8 | FAIL | FAIL |
| Collapse opens and closes on click | FAIL | FAIL |
| Angular generation and ng-bootstrap widgets | Not tested | Not tested |

Chromium 156.0.8078.4 passes 10 of 14 checks for each runtime; the four failures
come from the two existing plugin issues. All three independent browser controls
pass. The original plain-JWebMP JVM rendering gate, 24 JVM tests and compiler SSA
storage checks also pass. The previous core WASI gate was not rebuilt in this turn.

See the [render result](bootstrap-render-evidence/result.json),
[browser result](bootstrap-render-evidence/browser/result.json) and
[combined qualification](bootstrap-render-evidence/qualification.json).
Open the [saved WASI preview](bootstrap-render-evidence/browser/wasi.html) locally,
or inspect its [desktop screenshot](bootstrap-render-evidence/browser/wasi-desktop.png)
and [mobile screenshot](bootstrap-render-evidence/browser/wasi-mobile.png).

Java-to-C compilation took about 350 seconds and C-to-Wasm about 352 seconds.
The Wasmtime execution step took 6.595 seconds including startup/compilation;
these are acceptance-test timings, not rendering benchmarks. No additional
TeaVM compiler patch was needed beyond the existing revision 4.

This adds the actual `com.jwebmp.plugins:bootstrap:2.0.3-SNAPSHOT` plugin to the
injected Jackson 3 REST-client rendering workload. Qualification is deliberately
split between JVM/WASI rendering parity and behavior in a real browser. A matching
HTML string does not establish that a Bootstrap widget works.

## Components and requests

`bootstrap-render/` reuses the original injected application, DTO client, transport
and error-recovery sequence. `BootstrapRenderer` constructs actual `BSContainer`,
`BSRow`, `BSColumn`, `BSCard`, `BSCardBody`, `BSCardTitle`, `BSCardText`, `BSButton`,
`BSBadge` and `BSCollapse` components. HTML and typed CSS come from JWebMP's own
rendering methods; the experiment does not rewrite their classes or attributes.

The server supplies two inventory DTO lists, empty data and malformed JSON. Each
runtime must make five real, nonce-verified GET requests and produce eight outputs
(HTML/CSS for original, changed, empty and recovered data). Independent checks
cover content, Unicode and text escaping, component classes, deterministic IDs,
repeat rendering, provider singleton identity, decode recovery and cleanup.

The JVM uses the full Maven-generated module path and stock Jackson 3. The WASI
component uses the existing experimental Jackson, class-library, metadata and
TeaVM compiler profiles, with WASI HTTP resources/handles limited to 64.

## Browser findings

The browser check serves the raw output over loopback using pinned Bootstrap
**5.3.8** and Popper **2.11.8** assets. Bootstrap 5.3.8 is the version declared in
the plugin's metadata, not a claim about the newest Bootstrap release. npm archive
integrity and individual asset hashes are locked. Assets are supplied by the host;
Sass compilation and Angular/npm generation do not happen in WASI.

The current plugin emits Bootstrap 4 badge and collapse markup alongside its
Bootstrap 5 asset declaration:

| Component | Plugin output | Bootstrap 5 requirement |
| --- | --- | --- |
| Badge color | `badge-primary` | `text-bg-primary`, or suitable background/text utilities |
| Pill badge | `badge-pill` | `rounded-pill` |
| Collapse trigger | `data-toggle`, `data-target` | `data-bs-toggle`, `data-bs-target` |

These are established Bootstrap migration changes, documented in the
[official migration guide](https://getbootstrap.com/docs/5.3/migration/) and
[badge documentation](https://getbootstrap.com/docs/5.3/components/badge/).

Chromium checks desktop columns, mobile stacking, card and button styling,
disabled state, typed CSS, badge color/shape, collapse open/close behavior, escaping,
overflow and browser errors. Independent standard Bootstrap 5 control markup must
work with the same assets. Control markup never replaces the plugin output.
The browser command exits nonzero for broken widgets, even if rendering parity
passes. The underlying Bootstrap plugin source remains unchanged.

## Explicit component-only scope

The plugin brings Angular and Angular Forms into the full dependency graph.
Before execution, `BootstrapCatalog` checks the exact discovered lifecycle provider
set and reads the real plugin's asset annotations. Two Angular-generation hooks are
explicitly excluded on **both** runtimes:

- `com.jwebmp.core.base.angular.implementations.configurations.ConfigureImportReferences`
- `com.jwebmp.plugins.bootstrap.implementations.OnBootstrapComponentAdded`

No HTML-render providers may be present. Unexpected provider changes fail the
catalog check. This profile renders plain Bootstrap HTML components. It does not
qualify Angular generation, ng-bootstrap alerts/modals, browser hydration, arbitrary
plugins or GuicedEE application startup. The WASI adapter's opt-in property is
`guicedee.wasi.bootstrap.components`; the original empty-provider renderer keeps
its stricter behavior when that property is false.

The artifact is the real local plugin build. All 443 Java sources match its sources
archive, and its binary matches the clean Bootstrap checkout's target JAR at commit
`bd53c5df4514d5b21d6bc1e5137e7e82aa890df9`. See
[`source-provenance.json`](../bootstrap-render/source-provenance.json). The isolated
input lock contains 48 files across 16 local JWebMP/GuicedEE coordinates. The
original experiment's mixed Guice 2.5.1 / GuicedEE 2.6.0 dependency baseline is
preserved; this is not a new release qualification.

## Reproduce locally

```powershell
python scripts/prepare_render_inputs.py --lock bootstrap-render/local-inputs.lock.json --source-repository C:/Users/GedMarc/.m2/repository
python scripts/run_probe.py c-bootstrap-render
python scripts/check_bootstrap_browser.py
```

The second command builds and executes JVM/WASI rendering. The third requires
Python Playwright (tested with 1.64.1) and its Chromium browser, fetches only hash-locked assets if
missing, and tests the raw output from both runtimes. Evidence is written under
`target/evidence/c-bootstrap-render/`, with browser results, HTML previews and
screenshots in `browser/`. Servers, sockets and browser processes are closed after
the checks. No hosted runtime or public site is involved.
