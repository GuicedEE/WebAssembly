// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.TypeLiteral;
import com.google.inject.name.Named;
import com.guicedee.wasi.experiment.HttpTransport;
import com.guicedee.wasi.experiment.JacksonProbe;
import com.guicedee.wasi.experiment.WasiRestClient;
import java.util.List;
import tools.jackson.databind.ObjectMapper;

public final class RenderBindings extends AbstractModule {
    private final Class<? extends InventoryRenderer> renderer;
    public RenderBindings() { this(InventoryRenderer.class); }
    public RenderBindings(Class<? extends InventoryRenderer> renderer) { this.renderer = renderer; }
    @Override protected void configure() {
        binder().disableCircularProxies();
        bind(ObjectMapper.class).toInstance(JacksonProbe.mapper());
        if (renderer == InventoryRenderer.class) bind(InventoryRenderer.class).in(Singleton.class);
        else bind(InventoryRenderer.class).to(renderer).in(Singleton.class);
    }
    @Provides @Singleton @Named("inventory")
    public WasiRestClient<Void, List<JacksonProbe.Item>> inventory(ObjectMapper mapper, HttpTransport transport) {
        var type = mapper.getTypeFactory().constructType(new TypeLiteral<List<JacksonProbe.Item>>() {}.getType());
        return new WasiRestClient<>(mapper, transport, type, new WasiRestClient.Endpoint("GET", "/render/{variant}", 2000, 4096));
    }
}
