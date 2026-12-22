// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render;

import com.google.inject.Inject;
import com.guicedee.wasi.experiment.HttpTransport;
import com.guicedee.wasi.experiment.WasiHttpTransport;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Real loopback HTTP comparison transport; the codec/client/application are shared. */
public final class JvmHttpTransport implements HttpTransport, AutoCloseable {
    private final WasiHttpTransport.Config config;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    @Inject public JvmHttpTransport(WasiHttpTransport.Config config) { this.config = config; }
    @Override public WasiHttpTransport.Reply send(String method, String path, byte[] body, int timeout, int limit) {
        if (!method.equals("GET") || body != null) throw new IllegalArgumentException("Render comparison uses GET");
        try {
            var request = HttpRequest.newBuilder(URI.create("http://" + config.authority() + path))
                .timeout(Duration.ofMillis(timeout)).header("Accept", "application/json")
                .header("x-probe-token", config.fixtureToken()).GET().build();
            var response = http.send(request, HttpResponse.BodyHandlers.ofInputStream());
            try (var input = response.body()) {
                byte[] bytes = input.readNBytes(limit + 1);
                if (bytes.length > limit) throw new IllegalStateException("Response exceeds bound");
                if (!response.headers().firstValue("x-probe-token").orElse("").equals(config.fixtureToken()))
                    throw new AssertionError("Fixture response token");
                return new WasiHttpTransport.Reply(0, response.statusCode(), 0, bytes);
            }
        } catch (java.io.IOException | InterruptedException failure) {
            if (failure instanceof InterruptedException) Thread.currentThread().interrupt();
            throw new IllegalStateException("JVM HTTP exchange failed", failure);
        }
    }
    @Override public void close() { http.close(); }
}
