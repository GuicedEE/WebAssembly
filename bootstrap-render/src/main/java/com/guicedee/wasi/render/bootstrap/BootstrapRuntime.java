// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render.bootstrap;

import com.guicedee.client.IGuiceContext;
import java.util.Set;

/** Component-only profile. Angular code-generation hooks are explicitly excluded
 * on BOTH runtimes, after the JVM gate checks the exact discovered provider set. */
public final class BootstrapRuntime {
    private BootstrapRuntime() { }
    public static void initialize() {
        IGuiceContext.loaderClasses.put("com.jwebmp.core.databind.IOnComponentHtmlRender", Set.of());
        IGuiceContext.loaderClasses.put("com.jwebmp.core.databind.IOnComponentConfigured", Set.of());
    }
}
