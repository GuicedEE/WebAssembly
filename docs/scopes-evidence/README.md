# Local providers and scopes evidence

See [the continuation report](../scopes-compatibility.md) for tested behavior and limits. Final result snapshots
cover 20 JVM tests, nine passing WASI gates and two deliberately failing runtime comparisons. The comparison
gates retain `FAIL` and nonzero exits. `source-inputs.json` records the prepared source/build inputs, selected
Guice/Guava class hashes and all eleven final Wasm checksums. Binaries remain under `target/c/<probe>`.

`c-guice-scopes-thread-failure-*` and `monitor-diagnostic-stdout.txt` are earlier diagnostic runs, before the
monitor and consumed-exception repairs. The latter used temporary generated-C instrumentation to expose the
monitor owner/count. Those files are historical evidence; the final artifact contains no diagnostic instrumentation.

The compiler revision-2 artifact and pinned library versions are unchanged. New runtime repairs are isolated
in the experiment's compatibility extension. No remote CI run, publication or deployment is claimed.
