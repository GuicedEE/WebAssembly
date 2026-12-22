// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render.angular;

import com.guicedee.wasi.render.*;
import com.jwebmp.core.base.angular.client.services.AnnotationHelper;
import com.guicedee.client.IGuiceContext;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Singleton;
import com.guicedee.wasi.experiment.HttpTransport;
import com.guicedee.wasi.experiment.WasiHttpTransport;

public final class JvmAngularProbe {
    public static void main(String[] args) {
        AngularRuntime.initialize();
        var injector = Guice.createInjector(new RenderBindings(), new AbstractModule() {
            @Override protected void configure() {
                bind(AnnotationHelper.class).toInstance(AnnotationHelper.instance);
                bind(WasiHttpTransport.Config.class).toInstance(new WasiHttpTransport.Config(args[0], args[2]));
                bind(JvmHttpTransport.class).in(Singleton.class);
                bind(HttpTransport.class).to(JvmHttpTransport.class);
            }
        });
        AngularRuntime.use(injector);
        IGuiceContext.contexts.put("default",new JvmAngularContext(injector));
        try (var transport = injector.getInstance(JvmHttpTransport.class)) {
            injector.getInstance(AngularApplication.class).run();
        } finally { AngularRuntime.close(); }
    }
}
