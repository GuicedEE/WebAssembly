# WASI project filesystem spike

The opt-in `c-project-file` probe runs Java file operations through TeaVM's C
filesystem implementation against a single Wasmtime preopen at `/project`.
The host creates a temporary directory and verifies the generated file before
removing it. Java creates a directory, writes and reads UTF-8 bytes, checks file
types, and verifies that parent traversal cannot write outside the preopen.
The same module fails when the host supplies no preopen. Run with:

```powershell
python scripts/run_probe.py c-project-file
```

This is a narrow experimental bridge: host preopens enforce the capability
boundary; the bridge itself does not sandbox paths. The host must grant only
the intended disposable directory. Directory walking, links, timestamps,
concurrent writes and all `java.nio.file` operations remain unqualified.
In particular, `Files.readString` currently fails TeaVM compilation because
`BufferedReader.transferTo` is missing; the probe uses `readAllBytes`.
ClassGraph discovery, `TypeScriptCompiler.compileApp()`, routes and asset
generation have not yet been executed in WASI. No deployment has occurred.
