// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render.angular;

import java.util.ServiceLoader;
import java.util.Set;
import java.util.stream.Collectors;
import com.jwebmp.core.databind.IOnComponentConfigured;
import com.jwebmp.core.databind.IOnComponentHtmlRender;

public final class AngularCatalog {
    public static void main(String[] args) {
        var hooks=ServiceLoader.load(IOnComponentConfigured.class).stream().map(p->p.type().getName()).collect(Collectors.toSet());
        if(!hooks.equals(Set.of("com.jwebmp.core.base.angular.implementations.configurations.ConfigureImportReferences")))
            throw new AssertionError("Review changed Angular hook set: "+hooks);
        if(ServiceLoader.load(IOnComponentHtmlRender.class).stream().findAny().isPresent()) throw new AssertionError("Unexpected HTML render hook");
        System.out.println("ANGULAR_CATALOG_OK");
    }
}
