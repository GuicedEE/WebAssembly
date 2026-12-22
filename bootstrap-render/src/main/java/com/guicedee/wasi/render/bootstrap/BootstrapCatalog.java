// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render.bootstrap;

import java.util.ServiceLoader;
import java.util.Set;
import java.util.stream.Collectors;
import com.jwebmp.core.databind.IOnComponentConfigured;
import com.jwebmp.core.databind.IOnComponentHtmlRender;
import com.jwebmp.plugins.bootstrap.BootstrapPageConfigurator;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgStyleSheet;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;

/** Host-only inspection, before either execution; never constructs Angular providers. */
public final class BootstrapCatalog {
    public static void main(String[] args) {
        var hooks=ServiceLoader.load(IOnComponentConfigured.class).stream()
            .map(p->p.type().getName()).collect(Collectors.toSet());
        if(!hooks.equals(Set.of("com.jwebmp.plugins.bootstrap.implementations.OnBootstrapComponentAdded",
                "com.jwebmp.core.base.angular.implementations.configurations.ConfigureImportReferences")))
            throw new AssertionError("Review changed component hooks: "+hooks);
        if(ServiceLoader.load(IOnComponentHtmlRender.class).stream().findAny().isPresent())
            throw new AssertionError("Review new HTML render hooks");
        hooks.stream().sorted().forEach(h->System.out.println("EXCLUDED_ANGULAR_GENERATION_HOOK "+h));
        Class<?> config=BootstrapPageConfigurator.class;
        boolean found=false;
        for(var d:config.getAnnotationsByType(TsDependency.class)) {
            System.out.println("NPM_DEPENDENCY "+d.value()+" "+d.version());
            if(d.value().equals("bootstrap")) { if(!d.version().equals("^5.3.8")) throw new AssertionError("Review Bootstrap version"); found=true; }
        }
        if(!found) throw new AssertionError("Missing Bootstrap asset declaration");
        for(var s:config.getAnnotationsByType(NgStyleSheet.class)) System.out.println("STYLESHEET "+s.value());
        for(var s:config.getAnnotationsByType(NgScript.class)) System.out.println("SCRIPT "+s.value());
        System.out.println("BOOTSTRAP_CATALOG_OK");
    }
}
