// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.compiler;

import java.util.ServiceLoader;
import java.util.Set;

/** Explicit platform boundary for the component-only render gate. */
public final class JWebMPRenderPlatform {
    private static long nextId;
    private JWebMPRenderPlatform() { }
    /** Bootstrap HTML components only: Angular generation providers are catalogued
     * and explicitly excluded by the JVM gate before compilation. */
    public static Set<?> componentOnlyHooks(ServiceLoader<?> loader) { return Set.of(); }
    public static Set<?> angularHooks(ServiceLoader<?> loader) {
        var hooks = new java.util.LinkedHashSet<Object>();
        for (Object hook : loader) {
            if (!hook.getClass().getName().equals("com.jwebmp.core.base.angular.implementations.configurations.ConfigureImportReferences"))
                throw new UnsupportedOperationException("Unregistered Angular hook: " + hook.getClass().getName());
            hooks.add(hook);
        }
        return hooks;
    }
    public static Set<?> emptyHooks(ServiceLoader<?> loader) {
        if (loader.iterator().hasNext()) throw new UnsupportedOperationException("Render profile has no lifecycle hook providers");
        return Set.of();
    }
    public static String temporaryComponentId() {
        if (nextId == Long.MAX_VALUE) throw new IllegalStateException("Temporary component IDs exhausted");
        return "wasi-component-" + (++nextId);
    }
    public static Object unavailableContext() {
        throw new UnsupportedOperationException("Full GuicedEE context is outside the JWebMP render profile; use explicit Guice bindings");
    }
}
