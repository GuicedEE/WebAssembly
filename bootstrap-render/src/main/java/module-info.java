// SPDX-License-Identifier: Apache-2.0
module com.guicedee.wasi.bootstrap {
    requires com.guicedee.wasi.render;
    requires com.guicedee.wasi.experiment;
    requires com.jwebmp.plugins.bootstrap;
    requires com.jwebmp.core;
    requires org.apache.commons.text;
    uses com.jwebmp.core.databind.IOnComponentHtmlRender;
    uses com.jwebmp.core.databind.IOnComponentConfigured;
    exports com.guicedee.wasi.render.bootstrap;
    opens com.guicedee.wasi.render.bootstrap to com.google.guice, com.jwebmp.core;
}
