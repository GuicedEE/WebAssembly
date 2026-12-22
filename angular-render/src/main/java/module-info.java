// SPDX-License-Identifier: Apache-2.0
module com.guicedee.wasi.angular {
    requires com.guicedee.wasi.render;
    requires com.guicedee.wasi.experiment;
    requires com.jwebmp.core;
    requires com.jwebmp.core.angular;
    requires org.apache.commons.text;
    uses com.jwebmp.core.databind.IOnComponentHtmlRender;
    uses com.jwebmp.core.databind.IOnComponentConfigured;
    exports com.guicedee.wasi.render.angular;
    opens com.guicedee.wasi.render.angular to com.google.guice, com.jwebmp.core, tools.jackson.databind;
}
