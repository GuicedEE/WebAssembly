// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.compiler;

import java.util.ServiceLoader;
import java.util.Set;
import org.teavm.model.*;
import org.teavm.model.emit.ProgramEmitter;
import org.teavm.vm.spi.TeaVMHost;
import org.teavm.vm.spi.TeaVMPlugin;

/** Adapt platform boundaries only; JWebMP's HTML/CSS rendering code is unchanged. */
public final class JWebMPRenderMode implements TeaVMPlugin {
    @Override public void install(TeaVMHost host) {
        if (!Boolean.getBoolean("guicedee.wasi.render.platform")) return;
        boolean angular = Boolean.getBoolean("guicedee.wasi.angular.components");
        host.add((ClassHolderTransformer) (cls, context) -> {
            if (angular && cls.getName().equals("com.jwebmp.core.base.angular.client.services.AnnotationHelper")) {
                var method=cls.getMethods().stream().filter(m->m.getName().equals("lambda$new$0")).findFirst()
                    .orElseThrow(()->new IllegalStateException("Review changed Angular global discovery constructor"));
                var emitter=ProgramEmitter.create(method,context.getHierarchy());
                emitter.construct(UnsupportedOperationException.class,emitter.constant("Classpath-wide Angular global discovery is outside this explicit component profile")).raise();
            }
            if (angular && cls.getName().equals("com.jwebmp.core.base.angular.client.services.interfaces.IComponent")) {
                var method=cls.getMethod(new MethodDescriptor("getClassDirectory",Class.class,String.class));
                if(method==null) throw new IllegalStateException("Angular class directory API changed");
                var emitter=ProgramEmitter.create(method,context.getHierarchy());
                emitter.invoke("com.guicedee.wasi.render.angular.AngularRuntime","classDirectory",ValueType.object(String.class.getName()),emitter.var(1,Class.class)).returnValue();
            }
            if (angular && cls.getName().equals("com.jwebmp.core.base.angular.client.services.interfaces.ImportsStatementsComponent")) {
                var method=cls.getMethod(new MethodDescriptor("getRelativePath",java.io.File.class,java.io.File.class,String.class,String.class));
                if(method==null) throw new IllegalStateException("Angular relative path API changed");
                var emitter=ProgramEmitter.create(method,context.getHierarchy());
                emitter.invoke("com.guicedee.wasi.render.angular.AngularRuntime","relativePath",ValueType.object(String.class.getName()),
                    emitter.var(1,java.io.File.class),emitter.var(2,java.io.File.class),emitter.var(3,String.class)).returnValue();
            }
            if (cls.getName().equals("com.guicedee.client.IGuiceContext")) {
                for (var method : cls.getMethods()) {
                    if (!method.getModifiers().contains(ElementModifier.STATIC)) continue;
                    if (angular && method.getDescriptor().equals(new MethodDescriptor("get", Class.class, Object.class))) {
                        var emitter = ProgramEmitter.create(method, context.getHierarchy());
                        emitter.invoke("com.guicedee.wasi.render.angular.AngularRuntime", "resolve", ValueType.object(Object.class.getName()),
                            emitter.var(1, Class.class)).returnValue();
                    } else if (Set.of("loaderToSet", "loaderToSetNoInjection").contains(method.getName())) {
                        var emitter = ProgramEmitter.create(method, context.getHierarchy());
                        emitter.invoke(JWebMPRenderPlatform.class.getName(),
                            angular ? "angularHooks" : Boolean.getBoolean("guicedee.wasi.bootstrap.components") ? "componentOnlyHooks" : "emptyHooks", ValueType.object(Set.class.getName()),
                            emitter.var(1, ServiceLoader.class)).returnValue();
                    } else if (Set.of("getContext", "instance", "get", "getLoader").contains(method.getName())) {
                        var emitter = ProgramEmitter.create(method, context.getHierarchy());
                        emitter.invoke(JWebMPRenderPlatform.class.getName(), "unavailableContext", ValueType.object(Object.class.getName()))
                            .cast(method.getResultType()).returnValue();
                    }
                }
            }
            if (angular && cls.getName().equals("com.guicedee.guicedinjection.GuiceContext")) {
                for (var method : cls.getMethods()) {
                    if (method.getName().equals("<clinit>")) {
                        ProgramEmitter.create(method, context.getHierarchy()).exit();
                    }
                    if (method.getName().equals("instance") && method.getModifiers().contains(ElementModifier.STATIC)) {
                        var emitter = ProgramEmitter.create(method, context.getHierarchy());
                        emitter.invoke(JWebMPRenderPlatform.class.getName(), "unavailableContext", ValueType.object(Object.class.getName()))
                            .cast(method.getResultType()).returnValue();
                    }
                }
            }
            if (angular && cls.getName().equals("org.apache.logging.log4j.LogManager")) {
                for (var method : cls.getMethods()) {
                    if (method.getName().equals("<clinit>")) ProgramEmitter.create(method, context.getHierarchy()).exit();
                    else if (method.getName().equals("getLogger") || method.getName().equals("getRootLogger")) {
                        var emitter = ProgramEmitter.create(method, context.getHierarchy());
                        emitter.invoke("com.guicedee.wasi.render.angular.AngularConsoleLogger", "instance",
                            ValueType.object("org.apache.logging.log4j.Logger")).returnValue();
                    }
                }
            }
            if (cls.getName().equals("com.jwebmp.core.utilities.GUIDGenerator")) {
                var method = cls.getMethod(new MethodDescriptor("generateGuid", String.class));
                if (method == null) throw new IllegalStateException("JWebMP ID generator changed");
                var emitter = ProgramEmitter.create(method, context.getHierarchy());
                emitter.invoke(JWebMPRenderPlatform.class.getName(), "temporaryComponentId", ValueType.object(String.class.getName())).returnValue();
            }
        });
    }
}
