# Local coroutine and injection evidence

These snapshots correspond to the Windows continuation described in [the report](../coroutine-compatibility.md).
`source-inputs.json` identifies the uncommitted source/build inputs and verified Wasm artifacts. JVM results
and all 12 WASI results are retained, including the expected earlier-compiler failure. No CI run or deployment
is claimed. The Wasm binaries remain under `target/c/<probe>`; rebuild them with the commands in the report.

`*-initial-*` files are earlier diagnostic comparison runs from this turn, before the final platform and
reflection changes. The files without `initial` are the final results covered by the source manifest.

`compiler-revision1.json` records the earlier upstream entry-liveness backport. `compiler-revision2.json`
adds this experiment's SSA ordering repair. `compiler-coroutine.patch` is the full source delta from the
checksum-verified TeaVM 0.16.0 sources, including package relocation needed to compile against its published jar.
The original TeaVM artifacts are unchanged.
