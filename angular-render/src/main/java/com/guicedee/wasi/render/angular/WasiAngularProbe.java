// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render.angular;

import com.guicedee.wasi.render.*;
import com.jwebmp.core.base.angular.client.services.AnnotationHelper;
import com.guicedee.client.IGuiceContext;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.guicedee.wasi.experiment.HttpTransport;
import com.guicedee.wasi.experiment.WasiHttpTransport;

public final class WasiAngularProbe {
    public static void main(String[] args) {
        try {
            AngularRuntime.initialize();
            var injector = Guice.createInjector(new RenderBindings(), new AbstractModule() {
                @Override protected void configure() {
                    bind(AnnotationHelper.class).toInstance(AnnotationHelper.instance);
                bind(WasiHttpTransport.Config.class).toInstance(new WasiHttpTransport.Config(args[0], args[2]));
                    bind(HttpTransport.class).to(WasiHttpTransport.class);
                }
            });
            AngularRuntime.use(injector);
            injector.getInstance(AngularApplication.class).run();
        } catch (Throwable failure) {
            failure.printStackTrace(); throw failure;
        } finally { AngularRuntime.close(); WasiHttpTransport.flushLog(); }
    }
}
