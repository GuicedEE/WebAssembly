// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Singleton;
import com.guicedee.wasi.experiment.HttpTransport;
import com.guicedee.wasi.experiment.WasiHttpTransport;

public final class JvmRenderingProbe {
    public static void main(String[] args) {
        RenderRuntime.initialize();
        var injector = Guice.createInjector(new RenderBindings(), new AbstractModule() {
            @Override protected void configure() {
                bind(WasiHttpTransport.Config.class).toInstance(new WasiHttpTransport.Config(args[0], args[2]));
                bind(JvmHttpTransport.class).in(Singleton.class);
                bind(HttpTransport.class).to(JvmHttpTransport.class);
            }
        });
        try (var transport = injector.getInstance(JvmHttpTransport.class)) {
            injector.getInstance(RenderingApplication.class).run();
        }
    }
}
