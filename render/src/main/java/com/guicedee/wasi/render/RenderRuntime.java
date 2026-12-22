// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render;

import com.guicedee.client.IGuiceContext;
import java.util.Set;
import java.util.ServiceLoader;

/** Explicit empty lifecycle-hook registry for this component-only experiment. */
public final class RenderRuntime {
    private RenderRuntime() { }
    public static void initialize() {
        if (ServiceLoader.load(com.jwebmp.core.databind.IOnComponentHtmlRender.class).iterator().hasNext()
            || ServiceLoader.load(com.jwebmp.core.databind.IOnComponentConfigured.class).iterator().hasNext())
            throw new IllegalStateException("Render probe requires explicitly empty lifecycle hooks");
        IGuiceContext.loaderClasses.put("com.jwebmp.core.databind.IOnComponentHtmlRender", Set.of());
        IGuiceContext.loaderClasses.put("com.jwebmp.core.databind.IOnComponentConfigured", Set.of());
    }
}
