// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.experiment;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** File operations through TeaVM's filesystem and a single WASI preopen. */
public final class ProjectFileProbe {
    public static void main(String[] args) throws Exception {
        File directory = new File("/project/generated");
        if (!directory.mkdirs() || !directory.isDirectory()) throw new AssertionError("directory");
        Path asset = Path.of("/project/generated/asset.txt");
        Files.writeString(asset, "WASI Java asset\n", StandardCharsets.UTF_8);
        if (!new String(Files.readAllBytes(asset), StandardCharsets.UTF_8).equals("WASI Java asset\n")) throw new AssertionError("content");
        if (!asset.toFile().isFile()) throw new AssertionError("file");
        try {
            Files.writeString(Path.of("/project/../outside-java.txt"), "escape");
            throw new AssertionError("preopen escape accepted");
        } catch (java.io.IOException expected) { }
        System.out.println("WASI_PROJECT_FILE_OK directory read write escape-denied");
    }
}
