// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render.bootstrap;

import com.guicedee.wasi.render.*;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.guicedee.wasi.experiment.HttpTransport;
import com.guicedee.wasi.experiment.WasiHttpTransport;

public final class WasiBootstrapProbe {
    public static void main(String[] args) {
        try {
            BootstrapRuntime.initialize();
            var injector = Guice.createInjector(new RenderBindings(BootstrapRenderer.class), new AbstractModule() {
                @Override protected void configure() {
                    bind(WasiHttpTransport.Config.class).toInstance(new WasiHttpTransport.Config(args[0], args[2]));
                    bind(HttpTransport.class).to(WasiHttpTransport.class);
                }
            });
            injector.getInstance(RenderingApplication.class).run();
        } catch (Throwable failure) {
            failure.printStackTrace(); throw failure;
        } finally { WasiHttpTransport.flushLog(); }
    }
}
