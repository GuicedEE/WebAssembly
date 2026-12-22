"""Run one real gate; preserve compiler/runtime failures and return a failing exit code."""
import argparse
import datetime
import hashlib
import json
import os
import re
from pathlib import Path
import subprocess
import sys
import tempfile
import time
from wasmtime_tool import ROOT, install
from wasi_sdk_tool import install as install_sdk
from prepare_c import prepare

PROBES = {
    "c-inbound-json": ("InboundCalculation", None),
    "c-project-file": ("ProjectFileProbe", "WASI_PROJECT_FILE_OK directory read write escape-denied"),
    "c-array-gc": ("ArrayGcProbe", "WASI_ARRAY_GC_OK long double signed-zero subnormal decimal-tables twelve-collections"),
    "c-array-gc-legacy": ("ArrayGcProbe", "WASI_ARRAY_GC_OK long double signed-zero subnormal decimal-tables twelve-collections"),
    "c-monitor-gc": ("MonitorGcProbe", "WASI_MONITOR_GC_OK object reference-array primitive-array recursive ownership identity"),
    "c-monitor-gc-legacy": ("MonitorGcProbe", "WASI_MONITOR_GC_OK object reference-array primitive-array recursive ownership identity"),
    "c-reflective-annotation": ("ReflectiveAnnotationProbe", "WASI_REFLECTIVE_ANNOTATION_OK string integer boolean defaults"),
    "c-reflective-annotation-legacy": ("ReflectiveAnnotationProbe", "WASI_REFLECTIVE_ANNOTATION_OK string integer boolean defaults"),
    "c-deep-reflection": ("DeepReflectionProbe", "WASI_DEEP_REFLECTION_OK annotations generic-parameters stable-lifetime"),
    "c-deep-reflection-legacy": ("DeepReflectionProbe", "WASI_DEEP_REFLECTION_OK annotations generic-parameters stable-lifetime"),
    "c-typed-compiler": ("TypedCompilerProbe", "WASI_TYPED_COMPILER_OK annotated-generics primitive-arrays suspension"),
    "c-typed-compiler-legacy": ("TypedCompilerProbe", "WASI_TYPED_COMPILER_OK annotated-generics primitive-arrays suspension"),
    "c-numeric": ("NumericProbe", "WASI_NUMERIC_OK subnormal signed-zero extrema rounding"),
    "c-numeric-stock": ("NumericProbe", "WASI_NUMERIC_OK subnormal signed-zero extrema rounding"),
    "c-typed-http": ("TypedHttpProbe", "WASI_TYPED_HTTP_OK jackson3 real-guice get post errors cleanup"),
    "c-jackson": ("JacksonProbe", "WASI_JACKSON_OK dto annotation generic-list unicode null malformed recovery"),
    "c-jackson-stock": ("JacksonProbe", "WASI_JACKSON_OK dto annotation generic-list unicode null malformed recovery"),
    "c-http": ("HttpProbe", "WASI_HTTP_OK get post status transport timeout bounded-body cleanup"),
    "c-fiber-failure": ("FiberFailureProbe", "WASI_FIBER_FAILURE_OK repeated-interruption recovery sleep join"),
    "c-fiber-failure-legacy": ("FiberFailureProbe", "WASI_FIBER_FAILURE_OK repeated-interruption recovery sleep join"),
    "c-monitor": ("MonitorProbe", "WASI_MONITOR_OK async-collection wait notify-all join twelve-waiters"),
    "c-monitor-legacy": ("MonitorProbe", "WASI_MONITOR_OK async-collection wait notify-all join twelve-waiters"),
    "c-guice-scopes": ("GuiceScopeProbe", "WASI_GUICE_SCOPES_OK providers singleton scope cleanup failures isolation"),
    "c-properties": ("PropertiesProbe", "WASI_PROPERTIES_OK paths override clear"),
    "c-coroutine": ("CoroutineProbe", "WASI_COROUTINE_OK resumed-loop exception-handler preserved-parameters"),
    "c-coroutine-patched": ("CoroutineProbe", "WASI_COROUTINE_OK resumed-loop exception-handler preserved-parameters"),
    "c-keyset": ("KeySetProbe", "WASI_KEYSET_OK insertion backing iteration null capacity"),
    "c-annotations": ("AnnotationMetadataProbe", "WASI_ANNOTATIONS_OK type-use nested repeatable parameters bounds defaults"),
    "c-metadata": ("MetadataProbe", "WASI_METADATA_OK inheritance interfaces owner wildcard variable type-literal"),
    "c-guice-metadata": ("GuiceMinimalProbe", "WASI_GUICE_MINIMAL_OK constructor"),
    "c-parking": ("ParkingProbe", "WASI_PARKING_OK permits blocker timeout unpark interruption"),
    "c-future-patched": ("FutureProbe", "WASI_FUTURE_OK completion listeners failure cancellation delegation timeout multi-waiter interruption permits"),
    "c-future": ("FutureProbe", "WASI_FUTURE_OK completion listeners failure cancellation delegation timeout multi-waiter interruption permits"),
    "c-concurrency": ("ConcurrencyProbe", "WASI_CONCURRENCY_OK queue identity-cas update-retry lock-owner cooperative-thread"),
    "c-guice-classlib": ("GuiceMinimalProbe$WithClassLibrary", "WASI_GUICE_MINIMAL_OK constructor"),
    "c-baseline": ("BaselineProbe", "WASI_BASELINE_OK sum=42 exception=caught"),
    "c-runtime": ("RuntimeProbe", "WASI_RUNTIME_OK heap-gc array-clone timer"),
    "c-reflection": ("ReflectionProbe", "WASI_REFLECTION_OK constructor annotation generic-field method"),
    "c-guice-minimal": ("GuiceMinimalProbe", "WASI_GUICE_MINIMAL_OK constructor"),
    "c-guice-compat": ("GuiceMinimalProbe$WithReflection", "WASI_GUICE_MINIMAL_OK constructor"),
    "guice-minimal": ("GuiceMinimalProbe", "WASI_GUICE_MINIMAL_OK constructor"),
    "baseline": ("BaselineProbe", "WASI_BASELINE_OK sum=42 exception=caught"),
    "guice": ("GuiceProbe", "WASI_GUICE_OK constructor provider singleton scope interceptor"),
}


def verify_guice_inputs(classpath):
    """Check the jars actually supplied to the host or guest compiler against the portable baseline."""
    pins = json.loads((ROOT / "docs/portable-baseline-2.7.0-snapshot.json").read_text())
    files = {Path(entry).resolve() for entry in classpath.split(os.pathsep)}
    for relative, expected in pins["inputs"].items():
        pinned = ROOT / ".cache/m2" / relative
        # Maven may present the timestamped download under its SNAPSHOT filename.
        alias = pinned.with_name(f"{pinned.parent.parent.name}-{pinned.parent.name}.jar")
        selected = files.intersection({pinned, alias})
        if len(selected) != 1 or hashlib.sha256(selected.pop().read_bytes()).hexdigest() != expected:
            raise RuntimeError(f"Unexpected Guiced input for {relative}")
    return pins["inputs"]


def prepare_enhancer(step, maven):
    """Run Guice's enhancer emitter on the build JVM, and install only its guest output."""
    def checked(name, command):
        code, _ = step(name, command)
        if code:
            raise RuntimeError(f"{name} failed")

    with tempfile.TemporaryDirectory(dir=ROOT / "target", prefix="aot-") as directory:
        tools = Path(directory)
        guest = tools / "guest"
        guest.mkdir()
        cp_file = tools / "classpath.txt"
        checked("resolve-enhancer-inputs", [*maven, "compile",
                "org.apache.maven.plugins:maven-dependency-plugin:3.11.0:build-classpath",
                "-DincludeScope=runtime", f"-Dmdep.outputFile={cp_file}"])
        dependencies = cp_file.read_text().strip()
        verify_guice_inputs(dependencies)
        classpath = os.pathsep.join([str(ROOT / "target/classes"), dependencies])
        checked("compile-enhancer-tool", ["javac", "-cp", classpath, "-d", tools,
                "scripts/aot/PrepareServiceEnhancer.java"])
        source = tools / "PreparedCalls.java"
        checked("generate-enhancer", ["java", "-cp", str(tools) + os.pathsep + classpath,
                "com.google.inject.internal.aop.PrepareServiceEnhancer", guest, source])
        checked("compile-enhancer-registration", ["javac", "-cp", str(guest) + os.pathsep + classpath,
                "-d", guest, source, "scripts/aot/PreparedServiceBuilder.java"])
        jar = tools / "enhancer.jar"
        checked("package-enhancer", ["jar", "--create", "--file", jar, "-C", guest, "."])
        checked("install-enhancer", [*maven, "org.apache.maven.plugins:maven-install-plugin:3.1.4:install-file",
                f"-Dfile={jar}", "-DgroupId=com.guicedee.experimental", "-DartifactId=wasi-service-enhancer",
                "-Dversion=0.1.0-SNAPSHOT", "-Dpackaging=jar", "-DgeneratePom=true"])


def run(probe, compiler_revision=None):
    if compiler_revision is not None and probe not in (
            "c-coroutine-patched", "c-typed-compiler", "c-metadata", "c-annotations", "c-guice-scopes", "c-typed-http", "c-deep-reflection", "c-reflective-annotation"):
        raise ValueError("Compiler override is supported only on positive compiler/metadata/injection gates")
    if probe == "c-inbound-json":
        from run_inbound_probe import run as run_inbound
        return run_inbound()
    if probe in ("c-jwebmp-render", "c-bootstrap-render", "c-angular-render"):
        from run_render_probe import run as run_render
        return run_render(bootstrap=probe == "c-bootstrap-render", angular=probe == "c-angular-render")
    if probe in ("c-http", "c-typed-http"):
        from run_http_probe import run as run_http
        return run_http(typed=probe == "c-typed-http", compiler_revision=compiler_revision)
    run_name = probe if compiler_revision is None else f"{probe}-compiler-{compiler_revision}"
    evidence = ROOT / "target" / "evidence" / run_name
    evidence.mkdir(parents=True, exist_ok=True)
    # A failed compile must not leave an earlier successful runtime log looking current.
    for stale in ("missing-apis.txt", "execute-wasi.log", "compile-wasm.log"):
        (evidence / stale).unlink(missing_ok=True)
    result = {"probe": probe, "timestamp_utc": datetime.datetime.now(datetime.timezone.utc).isoformat(),
              "status": "FAIL", "steps": [], "http_component_tested": False}

    def step(name, command, timeout=900, env=None):
        start = time.monotonic()
        print(f"{probe}: {name}", flush=True)
        log = evidence / f"{name}.log"
        with log.open("w", encoding="utf-8") as output:
            try:
                code = subprocess.run([str(x) for x in command], cwd=ROOT, stdout=output,
                                      stderr=subprocess.STDOUT, timeout=timeout, env=env).returncode
            except subprocess.TimeoutExpired:
                output.write("\nPROCESS TIMEOUT\n")
                code = 124
        result["steps"].append({"name": name, "exit_code": code,
                                "elapsed_seconds": round(time.monotonic() - start, 3), "log": log.name})
        print(f"{probe}: {name} exit={code}", flush=True)
        if code:
            print("\n".join(log.read_text(encoding="utf-8", errors="replace").splitlines()[-30:]))
        return code, log

    try:
        step("java-version", ["java", "-version"])
        wrapper = ROOT / ("mvnw.cmd" if os.name == "nt" else "mvnw")
        maven = [wrapper, "-B", "-ntp", "-s", ".mvn/experiment-settings.xml", "-gs",
                 ".mvn/experiment-settings.xml", "-Dmaven.repo.local=" + str(ROOT / ".cache/m2")]
        step("maven-version", [wrapper, "-version"])
        if probe == "jvm":
            code, _ = step("jvm-tests", [*maven, "test"])
            result["status"] = "PASS" if code == 0 else "FAIL"
        else:
            c_backend = probe.startswith("c-") or probe in ("guice", "guice-minimal")
            injector = probe in ("guice", "guice-minimal", "c-guice-minimal", "c-guice-compat", "c-guice-classlib", "c-guice-metadata", "c-guice-scopes", "c-jackson", "c-jackson-stock")
            metadata = injector or probe in ("c-metadata", "c-annotations", "c-keyset", "c-typed-compiler", "c-typed-compiler-legacy", "c-deep-reflection", "c-deep-reflection-legacy", "c-reflective-annotation", "c-reflective-annotation-legacy", "c-monitor-gc", "c-monitor-gc-legacy", "c-array-gc", "c-array-gc-legacy")
            compatibility = metadata or probe in ("c-numeric", "c-fiber-failure", "c-monitor", "c-reflection", "c-guice-compat", "c-guice-classlib", "c-future", "c-future-patched")
            classlib = metadata or probe in ("c-concurrency", "c-guice-classlib", "c-future", "c-future-patched", "c-parking")
            result["compiler_backend"] = "TeaVM 0.16 C + wasi-sdk 34" if c_backend else "TeaVM 0.13 WASI"
            result["compatibility_extension"] = compatibility
            result["classlib_extension"] = classlib
            runtime = install()
            code, _ = step("wasmtime-version", [runtime, "--version"])
            if code:
                raise RuntimeError("Wasmtime did not start")
            main, expected = PROBES[probe]
            directory = ROOT / ("target/c" if c_backend else "target/wasi") / run_name
            artifact = directory / f"{probe}.wasm"
            artifact.unlink(missing_ok=True)
            profiles = ["wasi"]
            if probe == "c-jackson":
                from build_jackson_profile import VERSION
                code, _ = step("build-jackson-profile", [sys.executable, "scripts/build_jackson_profile.py"])
                if code: raise RuntimeError("Jackson compatibility profile failed to build")
                for artifact_name in ("jackson-core", "jackson-databind"):
                    code, _ = step("install-" + artifact_name, [*maven, "org.apache.maven.plugins:maven-install-plugin:3.1.4:install-file",
                        f"-Dfile=target/jackson-profile/{artifact_name}-{VERSION}.jar", f"-DpomFile=target/jackson-profile/{artifact_name}.pom"])
                    if code: raise RuntimeError("Jackson compatibility profile failed to install")
                maven.append(f"-Djackson.version={VERSION}")
                maven.append("-Dguicedee.wasi.typed=true")
                result["jackson_profile"] = json.loads((ROOT / "target/jackson-profile/profile.json").read_text())
            if classlib:
                code, _ = step("build-classlib", [*maven, "-f", "classlib/pom.xml", "-DskipTests", "install"])
                if code: raise RuntimeError("Class-library extension failed to build")
                profiles.append("classlib-compat")
            if compatibility:
                code, _ = step("build-compatibility", [*maven, "-f", "compatibility/pom.xml", "-DskipTests", "install"])
                if code: raise RuntimeError("Compiler extension failed to build")
                profiles.append("guice-compat")
            if metadata:
                result["metadata_extension"] = True
                code, _ = step("build-metadata", [*maven, "-f", "metadata/pom.xml", "-DskipTests", "install"])
                if code: raise RuntimeError("Metadata extension failed to build")
                profiles.append("metadata-compat")
            if probe in ("c-fiber-failure", "c-fiber-failure-legacy", "c-monitor", "c-monitor-legacy", "c-future-patched", "c-coroutine", "c-coroutine-patched") or metadata:
                revision = 1 if probe == "c-coroutine" else 2
                if probe == "c-typed-compiler": revision = 3
                if probe == "c-deep-reflection": revision = 4
                if probe == "c-deep-reflection-legacy": revision = 3
                if probe == "c-reflective-annotation": revision = 5
                if probe == "c-reflective-annotation-legacy": revision = 4
                if probe in ("c-monitor-gc", "c-monitor-gc-legacy"): revision = 5
                if probe in ("c-array-gc", "c-array-gc-legacy"): revision = 5
                if compiler_revision is not None: revision = compiler_revision
                version = f"0.16.0-guicedee-wasi-{revision}"
                result["compiler_backport"] = version
                code, _ = step("build-compiler-fix", [sys.executable, "scripts/build_teavm_fix.py", "--revision", revision])
                if code: raise RuntimeError("Compiler backport failed to build")
                code, _ = step("install-compiler-fix", [*maven, "org.apache.maven.plugins:maven-install-plugin:3.1.4:install-file",
                    f"-Dfile=target/compiler-fix/teavm-core-{version}.jar", "-DpomFile=target/compiler-fix/pom.xml"])
                if code: raise RuntimeError("Compiler backport failed to install")
                result["compiler_backport_details"] = json.loads((ROOT / "target/compiler-fix/backport.json").read_text())
                profiles.append("compiler-fix")
                maven.append(f"-Dcompiler.fix.version={version}")
            extra = ["-Dteavm.version=0.16.0", "-Dprobe.targetType=C", f"-Dprobe.outputDirectory={directory}"] if c_backend else []
            if probe == "guice":
                prepare_enhancer(step, maven)
                profiles.append("prepared-aop")
                extra.append("-Dguicedee.wasi.preparedAop=true")
                result["aot_interception"] = "GuiceProbe.Service.value"
            if injector:
                extra.append("-e")
            compiler_env = None
            if metadata:
                compiler_env = os.environ.copy()
                compiler_env["MAVEN_OPTS"] = compiler_env.get("MAVEN_OPTS", "") + " -Xmx4g -Xss16m"
                result["compiler_max_heap_mib"] = 4096
            code, compile_log = step("compile-c" if c_backend else "compile-wasi",
                                    [*maven, "-P" + ",".join(profiles), "-DskipTests", f"-Dprobe={probe}",
                                     f"-Dprobe.mainClass=com.guicedee.wasi.experiment.{main}", *extra, "process-classes"], env=compiler_env)
            if code:
                result["failed_gate"] = "Java to C compilation" if c_backend else "WASI compilation"
                missing = list(dict.fromkeys(re.findall(r"^\[ERROR\] (?:Class|Method|Field) .+",
                                                        compile_log.read_text(encoding="utf-8", errors="replace"), re.M)))
                result["missing_api_diagnostics"] = len(missing)
                (evidence / "missing-apis.txt").write_text("\n".join(missing) + "\n", encoding="utf-8")
            if code == 0 and injector:
                classpath = re.search(r"Using the following classpath for TeaVM: (.+)",
                                      compile_log.read_text(encoding="utf-8", errors="replace"))
                if not classpath:
                    raise RuntimeError("Missing TeaVM input classpath")
                result["guiced_inputs"] = verify_guice_inputs(classpath[1].strip())
                result["guiced_release"] = "2.7.0-SNAPSHOT"
            if code == 0 and c_backend:
                sdk = install_sdk()
                clang = sdk / "bin" / ("clang.exe" if os.name == "nt" else "clang")
                step("clang-version", [clang, "--version"])
                prepare(directory, restore_class_roots=probe in ("c-monitor-gc", "c-monitor-gc-legacy", "c-array-gc", "c-array-gc-legacy"),
                    retain_monitors=probe in ("c-monitor-gc", "c-array-gc", "c-array-gc-legacy"), align_heap=probe == "c-array-gc",
                    project_filesystem=probe == "c-project-file")
                optimization = "-O0" if injector else "-O1"
                result["c_optimization"] = optimization
                stack_options = []
                if injector:
                    result["c_stack_bytes"] = 4 * 1024 * 1024
                    stack_options = ["-Wl,-z,stack-size=4194304"]
                code, _ = step("compile-wasm", [clang, f"--sysroot={sdk / 'share/wasi-sysroot'}", optimization,
                                               "-mllvm", "-wasm-enable-sjlj", "-mllvm", "-wasm-use-legacy-eh=false",
                                               "-mexception-handling", "-Wno-incompatible-pointer-types", "-Wno-int-conversion", "-Wno-parentheses-equality",
                                               directory / "wasi_all.c", "-lsetjmp", "-lm", *stack_options, "-o", artifact])
                if code: result["failed_gate"] = "C to WASI compilation"
            if code == 0:
                result["wasm_bytes"] = artifact.stat().st_size
                result["wasm_sha256"] = hashlib.sha256(artifact.read_bytes()).hexdigest()
                arguments = ["--wasi-limits"] if probe in ("c-concurrency", "c-guice-classlib", "c-metadata") else []
                if probe in ("c-jackson", "c-jackson-stock", "c-numeric", "c-numeric-stock"): arguments = ["--wasi"]
                if probe == "c-properties":
                    arguments = ["/", "/tmp"]
                if probe == "c-project-file":
                    with tempfile.TemporaryDirectory(prefix="wasi-java-project-") as temp:
                        project = Path(temp) / "project"
                        project.mkdir()
                        code, log = step("execute-wasi", [runtime, "run", "-W", "exceptions=y", "-W", "timeout=30s", "--dir", str(project) + "::/project", artifact], timeout=60)
                        result["host_asset_verified"] = (project / "generated/asset.txt").read_bytes() == b"WASI Java asset\n" if code == 0 else False
                        if not result["host_asset_verified"]: code = 1
                        denied, _ = step("execute-without-preopen", [runtime, "run", "-W", "exceptions=y", "-W", "timeout=30s", artifact], timeout=60)
                        result["missing_preopen_rejected"] = denied != 0
                        if not result["missing_preopen_rejected"]: code = 1
                else:
                    code, log = step("execute-wasi", [runtime, "run", "-W", "exceptions=y", "-W", "timeout=30s", artifact, *arguments], timeout=60)
                result["marker_found"] = expected in log.read_text(encoding="utf-8", errors="replace").splitlines()
                if probe == "c-guice-scopes":
                    lines = log.read_text(encoding="utf-8", errors="replace").splitlines()
                    checkpoints = ["WASI_GUICE_PROVIDERS_SINGLETON_OK", "WASI_GUICE_SCOPE_LIFECYCLE_OK",
                                   "WASI_GUICE_PROVISION_FAILURES_OK", "WASI_GUICE_CLEANUP_FAILURES_OK",
                                   "WASI_GUICE_SCOPE_THREADS_OK"]
                    result["checkpoints"] = {marker: marker in lines for marker in checkpoints}
                    result["marker_found"] = result["marker_found"] and all(result["checkpoints"].values())
                if probe in ("c-guice-compat", "c-guice-classlib"):
                    required = PROBES["c-reflection" if probe == "c-guice-compat" else "c-concurrency"][1]
                    result["marker_found"] = result["marker_found"] and required in log.read_text(encoding="utf-8", errors="replace").splitlines()
                if probe in ("c-concurrency", "c-guice-classlib"):
                    result["limits_marker_found"] = "WASI_CONCURRENCY_LIMITS_OK blocking timed condition fair rejected" in log.read_text(encoding="utf-8", errors="replace").splitlines()
                    result["marker_found"] = result["marker_found"] and result["limits_marker_found"]
                if probe == "c-metadata":
                    result["limits_marker_found"] = "WASI_METADATA_LIMITS_OK unavailable metadata rejected" in log.read_text(encoding="utf-8", errors="replace").splitlines()
                    result["marker_found"] = result["marker_found"] and result["limits_marker_found"]
                if probe == "c-properties" and code == 0:
                    result["default_paths_marker_found"] = "WASI_PROPERTIES_PATHS_OK" in log.read_text(encoding="utf-8").splitlines()
                    code, env_log = step("execute-wasi-configured", [runtime, "run", "-W", "exceptions=y", "-W", "timeout=30s",
                        "--env", "HOME=/guest/home", "--env", "TMPDIR=/guest/tmp", artifact, "/guest/home", "/guest/tmp"], timeout=60)
                    result["configured_paths_marker_found"] = "WASI_PROPERTIES_PATHS_OK" in env_log.read_text(encoding="utf-8").splitlines()
                    result["marker_found"] = result["marker_found"] and result["default_paths_marker_found"] and result["configured_paths_marker_found"]
                result["status"] = "PASS" if code == 0 and result["marker_found"] else "FAIL"
                result["failed_gate"] = None if result["status"] == "PASS" else "WASI execution/output"
    except Exception as error:
        result["error"] = str(error)
    finally:
        (evidence / "result.json").write_text(json.dumps(result, indent=2) + "\n", encoding="utf-8")
        print(json.dumps(result, indent=2), flush=True)
    return 0 if result["status"] == "PASS" else 1


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("probe", choices=["jvm", "c-jwebmp-render", "c-bootstrap-render", "c-angular-render", *PROBES])
    parser.add_argument("--compiler-revision", type=int, choices=[1, 2, 3, 4, 5])
    args = parser.parse_args()
    sys.exit(run(args.probe, args.compiler_revision))
