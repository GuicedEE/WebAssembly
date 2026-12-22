// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render.angular;

import com.google.inject.Injector;
import com.guicedee.client.IGuiceContext;
import com.jwebmp.core.base.angular.client.services.AnnotationsMap;
import com.jwebmp.core.base.angular.implementations.configurations.ConfigureImportReferences;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Explicit component registry; no classpath-wide globals or application scanning. */
public final class AngularRuntime {
    private static Injector injector;
    private static final Map globals = new HashMap();
    private AngularRuntime() { }
    public static void initialize() {
        var snapshotSet = new java.util.concurrent.CopyOnWriteArraySet<String>();
        snapshotSet.add("first"); snapshotSet.add(null);
        var snapshot = snapshotSet.iterator();
        snapshotSet.remove("first"); snapshotSet.add("later");
        if (!snapshot.next().equals("first") || snapshot.next()!=null || snapshot.hasNext()
                || snapshotSet.add("later") || !snapshotSet.removeIf(v->v==null))
            throw new AssertionError("Copy-on-write snapshot semantics");
        try { snapshot.remove(); throw new AssertionError("Snapshot iterator mutation accepted"); }
        catch(UnsupportedOperationException expected) { }
        snapshotSet.clear();
        globals.putAll(AnnotationsMap.ngAllGlobals);
        AnnotationsMap.ngAllGlobals.clear();
        IGuiceContext.loaderClasses.put("com.jwebmp.core.databind.IOnComponentHtmlRender",Set.of());
        IGuiceContext.loaderClasses.put("com.jwebmp.core.databind.IOnComponentConfigured",Set.of(ConfigureImportReferences.class));
    }
    public static String classDirectory(Class<?> type) {
        while(type.isArray()) type=type.getComponentType();
        if(type.isPrimitive()) return "java.lang";
        String name=type.getName(); int separator=name.lastIndexOf('.');
        return separator<0?"":name.substring(0,separator);
    }
    public static String relativePath(java.io.File from,java.io.File to,String extension) {
        return com.jwebmp.core.base.angular.client.services.interfaces.ImportsStatementsComponent.getRelativePath(from.getPath(),to.getPath());
    }
    public static void use(Injector value) { injector=value; }
    public static Object resolve(Class<?> type) {
        if(injector==null) throw new IllegalStateException("Angular injector not initialized");
        if(!type.getName().equals("com.jwebmp.core.base.angular.client.services.AnnotationHelper"))
            throw new UnsupportedOperationException("Unregistered Angular platform service: "+type.getName());
        return injector.getInstance(type);
    }
    public static void close() {
        injector=null; IGuiceContext.contexts.clear(); IGuiceContext.loaderClasses.clear();
        AnnotationsMap.ngAllGlobals.putAll(globals); globals.clear();
    }
}
