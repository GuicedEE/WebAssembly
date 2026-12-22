// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render.bootstrap;

import com.google.inject.Inject;
import com.guicedee.wasi.experiment.JacksonProbe.Item;
import com.guicedee.wasi.render.InventoryRenderer;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.base.html.H2;
import com.jwebmp.core.base.html.Paragraph;
import com.jwebmp.core.base.html.attributes.HeaderTypes;
import com.jwebmp.core.htmlbuilder.css.colours.ColourNames;
import com.jwebmp.core.htmlbuilder.css.measurement.MeasurementCSSImpl;
import com.jwebmp.core.htmlbuilder.css.measurement.MeasurementTypes;
import com.jwebmp.plugins.bootstrap.containers.BSContainer;
import com.jwebmp.plugins.bootstrap.containers.BSRow;
import com.jwebmp.plugins.bootstrap.containers.BSColumn;
import com.jwebmp.plugins.bootstrap.options.BSColumnOptions;
import com.jwebmp.plugins.bootstrap.cards.BSCard;
import com.jwebmp.plugins.bootstrap.buttons.BSButton;
import com.jwebmp.plugins.bootstrap.badge.BSBadge;
import com.jwebmp.plugins.bootstrap.badge.BSBadgeOptions;
import com.jwebmp.plugins.bootstrap.collapse.BSCollapse;
import java.util.List;
import org.apache.commons.text.StringEscapeUtils;

/** Real plugin components, with no rewritten Bootstrap classes or data attributes. */
public final class BootstrapRenderer extends InventoryRenderer {
    @Inject public BootstrapRenderer() { }
    @Override public Output render(List<Item> items) {
        DivSimple<?> root = new DivSimple<>();
        root.setID("inventory").setTiny(true).addClass("inventory-card");
        root.getCss().getBackground().setBackgroundColor$(ColourNames.AliceBlue);
        root.getCss().getPadding().setPaddingLeft(new MeasurementCSSImpl(12, MeasurementTypes.Pixels));
        root.getCss().getFont().setFontSize(new MeasurementCSSImpl(16, MeasurementTypes.Pixels));
        try {
            root.add(new H2<>("Inventory").setID("inventory-title"));
            BSContainer<?> container = new BSContainer<>(); container.setID("inventory-container"); root.add(container);
            BSRow<?> row = new BSRow<>(); row.setID("inventory-row"); container.add(row);
            if (items.isEmpty()) root.add(new Paragraph<>("No items available").setID("inventory-empty"));
            for (int i=0; i<items.size(); i++) {
                Item item=items.get(i); String id="item-"+i;
                BSColumn<?> column = new BSColumn<>(BSColumnOptions.Col_12, BSColumnOptions.Col_Md_6);
                column.setID(id+"-column"); row.add(column);
                BSCard<?> card = new BSCard<>(); card.setID(id); column.add(card);
                var body=card.addCardBody(); body.setID(id+"-body");
                var title=body.addTitle(HeaderTypes.H5, StringEscapeUtils.escapeHtml4(item.name==null?"Unnamed item":item.name));
                title.setID(id+"-name"); title.getCss().getFont().setFontSize(new MeasurementCSSImpl(18, MeasurementTypes.Pixels));
                body.addText("Quantity: "+item.quantity).setID(id+"-quantity");
                body.addText("Price: "+item.price).setID(id+"-price");
                BSBadge<?> badge=new BSBadge<>("Available", true, BSBadgeOptions.Badge_Primary);
                badge.setID(id+"-badge"); body.add(badge);
                BSButton<?> button=new BSButton<>("Details"); button.setID(id+"-toggle"); button.setPrimary(true); body.add(button);
                DivSimple<?> details=new DivSimple<>(); details.setID(id+"-details");
                details.add(new Paragraph<>(StringEscapeUtils.escapeHtml4(String.join(", ",item.tags))).setID(id+"-tags"));
                body.add(details); BSCollapse.link(button, details, true);
                BSButton<?> disabled=new BSButton<>("Unavailable"); disabled.setID(id+"-disabled"); disabled.setPrimary(true).setDisabled(true); body.add(disabled);
            }
            String css=root.renderCss(0).toString(), html=root.toString(true);
            if(!html.equals(root.toString(true)) || !css.equals(root.renderCss(0).toString()))
                throw new AssertionError("Repeated Bootstrap rendering changed output");
            return new Output(html,css);
        } finally {
            root.destroy();
            if(!root.getChildren().isEmpty()) throw new AssertionError("Bootstrap children not released");
        }
    }
}
