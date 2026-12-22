// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render.angular;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.name.Named;
import com.guicedee.wasi.experiment.JacksonProbe.Item;
import com.guicedee.wasi.experiment.WasiRestClient;
import com.jwebmp.core.base.angular.client.services.interfaces.IComponent;
import com.jwebmp.core.base.angular.services.compiler.generators.TypeScriptCodeGenerator;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Map;

public final class AngularApplication {
    private final WasiRestClient<Void,List<Item>> client;
    private final Provider<WasiRestClient<Void,List<Item>>> provider;
    @Inject public AngularApplication(@Named("inventory") WasiRestClient<Void,List<Item>> client,
            @Named("inventory") Provider<WasiRestClient<Void,List<Item>>> provider) {
        this.client=client; this.provider=provider;
    }
    private record Bundle(String html,String css,String ts) { }
    private Bundle render(String variant) {
        var component=new AngularInventory(client.send(null,Map.of("variant",variant),Map.of()));
        var app=new ProbeApp(); IComponent.app.set(app);
        var generator=new TypeScriptCodeGenerator(app);
        try {
            String ts=generator.generateTypeScriptForComponent(component);
            if(ts.isBlank() || !component.getProperties().containsKey("AngularConfiguration"))
                throw new AssertionError("Actual Angular configuration hook did not execute");
            if(!ts.equals(generator.generateTypeScriptForComponent(component))) throw new AssertionError("Generator cache changed output");
            generator.clearTypeScriptCache(component);
            if(!ts.equals(generator.generateTypeScriptForComponent(component))) throw new AssertionError("Regeneration changed output");
            String css=component.renderCss(0).toString(), html=component.toString(true);
            if(!html.equals(component.toString(true))) throw new AssertionError("Repeated template render changed");
            return new Bundle(html,css,ts);
        } finally {
            generator.clearTypeScriptCache(null); component.destroy(); app.destroy();
            IComponent.app.remove(); IComponent.currentAppFile.remove();
            if(!component.getChildren().isEmpty() || IComponent.app.get()!=null) throw new AssertionError("Angular cleanup");
        }
    }
    private static void file(String label,String filename,String value) {
        System.out.println("ANGULAR_FILE "+label+" "+filename+" "+Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8)));
    }
    private static void output(String label,Bundle b) {
        file(label,"AngularInventory.html",b.html()); file(label,"AngularInventory.scss",b.css()); file(label,"AngularInventory.ts",b.ts());
    }
    public void run() {
        if(provider.get()!=client) throw new AssertionError("Injected singleton identity");
        var alpha=render("alpha"); output("alpha",alpha);
        var beta=render("beta"); output("beta",beta);
        if(alpha.html().equals(beta.html())) throw new AssertionError("DTO change not reflected");
        output("empty",render("empty"));
        try { render("malformed"); throw new AssertionError("Malformed JSON accepted"); }
        catch(WasiRestClient.Failure f) { if(!f.stage.equals("decode") || f.status!=200) throw new AssertionError("Decode failure context",f); }
        var recovery=render("alpha"); output("recovery",recovery);
        if(!alpha.equals(recovery)) throw new AssertionError("Recovery changed generated files");
        System.out.println("ANGULAR_GENERATION_OK injected-client dto hook typescript template css cache recovery cleanup");
    }
}
