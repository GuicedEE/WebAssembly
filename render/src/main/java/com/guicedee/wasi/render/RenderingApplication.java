// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.name.Named;
import com.guicedee.wasi.experiment.JacksonProbe.Item;
import com.guicedee.wasi.experiment.WasiRestClient;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;

public final class RenderingApplication {
    private final WasiRestClient<Void, List<Item>> client;
    private final Provider<WasiRestClient<Void, List<Item>>> provider;
    private final InventoryRenderer renderer;
    @Inject public RenderingApplication(@Named("inventory") WasiRestClient<Void, List<Item>> client,
            @Named("inventory") Provider<WasiRestClient<Void, List<Item>>> provider, InventoryRenderer renderer) {
        this.client = client; this.provider = provider; this.renderer = renderer;
    }
    private InventoryRenderer.Output render(String variant) {
        return renderer.render(client.send(null, Map.of("variant", variant), Map.of()));
    }
    private void output(String label, InventoryRenderer.Output out) {
        System.out.println("JWEBMP_HTML " + label + " " + Base64.getEncoder().encodeToString(out.html().getBytes(StandardCharsets.UTF_8)));
        System.out.println("JWEBMP_CSS " + label + " " + Base64.getEncoder().encodeToString(out.css().getBytes(StandardCharsets.UTF_8)));
    }
    public void run() {
        if (provider.get() != client) throw new AssertionError("Named provider singleton");
        var alpha = render("alpha"); output("alpha", alpha);
        var beta = render("beta"); output("beta", beta);
        if (alpha.html().equals(beta.html())) throw new AssertionError("Changed DTOs did not change HTML");
        output("empty", render("empty"));
        try { render("malformed"); throw new AssertionError("Malformed DTO accepted"); }
        catch (WasiRestClient.Failure failure) {
            if (!failure.stage.equals("decode") || failure.status != 200) throw new AssertionError("Mapping failure context", failure);
        }
        var recovered = render("alpha"); output("recovery", recovered);
        if (!recovered.equals(alpha)) throw new AssertionError("Fresh component output changed after mapping failure");
        System.out.println("JWEBMP_RENDER_OK injected-client dto html css repeat empty recovery cleanup");
    }
}
