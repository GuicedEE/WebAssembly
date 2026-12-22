// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.compiler;

import java.util.ArrayList;
import java.util.Collection;
import org.teavm.extension.introspect.*;
import org.teavm.extension.spi.reflection.ReflectionPolicy;

/** Explicit closed set of application members retained for runtime reflection. */
public final class ProbeReflectionPolicy implements ReflectionPolicy {
    private static org.teavm.parsing.resource.ResourceProvider inputs;
    private static boolean typedProfile;
    private static boolean renderProfile;
    private static boolean angularProfile;
    static void initialize(org.teavm.parsing.resource.ResourceProvider resources) {
        inputs = resources;
        typedProfile = Boolean.getBoolean("guicedee.wasi.typed");
        renderProfile = Boolean.getBoolean("guicedee.wasi.render");
        angularProfile = Boolean.getBoolean("guicedee.wasi.angular.components");
    }
    private static boolean dto(String name) {
        return name.equals("com.guicedee.wasi.experiment.JacksonProbe$Item")
            || name.equals("com.guicedee.wasi.experiment.JacksonProbe$Detail")
            || name.equals("com.guicedee.wasi.experiment.TypedHttpProbe$BrokenBody");
    }
    private static boolean injectable(String name) {
        return name.equals("com.guicedee.wasi.experiment.TypedHttpProbe$Clients")
            || name.equals("com.guicedee.wasi.experiment.TypedHttpProbe$Application")
            || name.equals("com.guicedee.wasi.experiment.TypedHttpProbe$Bindings")
            || name.equals("com.guicedee.wasi.experiment.WasiHttpTransport")
            || name.equals("com.guicedee.wasi.experiment.InboundCalculation$Handler")
            || name.equals("com.guicedee.wasi.experiment.InboundCalculation$Calculator")
            || name.equals("com.guicedee.wasi.experiment.InboundCalculation$Limits");
    }
    private static boolean applicationInput(IntrospectClass<?> cls) {
        if (cls == null || !cls.name().startsWith("com.guicedee.wasi.experiment.")) return false;
        if (inputs == null) throw new IllegalStateException("Reflection inputs not initialized");
        // Generated annotation implementations have native-data fields, not Java
        // reflection types. Retain members only for actual application class files.
        return inputs.getResource(cls.name().replace('.', '/') + ".class") != null;
    }
    @Override public Collection<IntrospectMember> classAccessibleMembers(IntrospectClass<?> cls) {
        var result = new ArrayList<IntrospectMember>();
        // Retain annotation interfaces from real inputs, never TeaVM's synthetic
        // implementations: their constructors carry native-data pointers, which
        // have no Java reflection class or portable constructor signature.
        if (angularProfile && cls != null && cls.name().startsWith("com.jwebmp.core.base.angular.client.annotations.")
                && inputs.getResource(cls.name().replace('.', '/') + ".class") != null)
            result.addAll(cls.declaredMethods());
        if (renderProfile && cls != null) {
            // The field-based CSS implementation objects need reflection. Enums,
            // composers and generated annotation carriers do not.
            if (cls.name().startsWith("com.jwebmp.core.htmlbuilder.css.") && cls.name().endsWith("CSSImpl"))
                result.addAll(cls.declaredFields());
            if (java.util.Set.of("com.guicedee.wasi.render.InventoryRenderer", "com.guicedee.wasi.render.RenderingApplication",
                    "com.guicedee.wasi.render.RenderBindings", "com.guicedee.wasi.render.bootstrap.BootstrapRenderer",
                    "com.guicedee.wasi.render.angular.AngularApplication").contains(cls.name())) {
                for (var method : cls.declaredMethods()) {
                    if (method.isConstructor() || method.name().equals("inventory")) result.add(method);
                }
            }
        }
        if (applicationInput(cls)) {
            if (cls.name().equals("com.guicedee.wasi.experiment.TypedCompilerProbe$Target")) {
                for (var method : cls.declaredMethods()) if (method.isConstructor()) result.add(method);
            } else if (!typedProfile || dto(cls.name())) {
                result.addAll(cls.declaredMethods());
                result.addAll(cls.declaredFields());
            } else if (injectable(cls.name())) {
                // Register injection constructors and provider methods, not probe
                // runners/main methods that recursively bootstrap the whole graph.
                for (var method : cls.declaredMethods()) {
                    if (method.isConstructor() || (cls.name().endsWith("$Bindings")
                        && java.util.Set.of("get", "post", "list").contains(method.name()))) result.add(method);
                }
            }
        }
        if (cls != null && (cls.name().equals("com.google.common.util.concurrent.AbstractFutureState")
                || cls.name().equals("com.google.common.util.concurrent.AbstractFutureState$Waiter"))) {
            // Guava's fallback creates real AtomicReferenceFieldUpdaters for these fields.
            result.addAll(cls.declaredFields());
        }
        if (cls != null) {
            if (cls.name().equals("com.google.inject.internal.Annotations")) {
                result.add(cls.declaredJavaMethod("determineAnnotationToStringConfig"));
            }
            String parser = switch (cls.name()) {
                case "java.lang.Integer" -> "parseInt";
                case "java.lang.Long" -> "parseLong";
                case "java.lang.Boolean" -> "parseBoolean";
                case "java.lang.Byte" -> "parseByte";
                case "java.lang.Short" -> "parseShort";
                case "java.lang.Float" -> "parseFloat";
                case "java.lang.Double" -> "parseDouble";
                default -> null;
            };
            if (parser != null) {
                // Guice installs these standard converters by reflective method lookup.
                var method = cls.declaredJavaMethod(parser, String.class);
                if (method == null) throw new IllegalStateException("Missing primitive parser: " + cls.name());
                result.add(method);
            }
        }
        return result;
    }
    @Override public boolean isClassFoundByName(IntrospectClass<?> cls) {
        return applicationInput(cls) && (!typedProfile || dto(cls.name()) || injectable(cls.name()));
    }
}
