// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render;

import com.google.inject.Inject;
import com.guicedee.wasi.experiment.JacksonProbe.Item;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.base.html.H2;
import com.jwebmp.core.base.html.Paragraph;
import com.jwebmp.core.htmlbuilder.css.colours.ColourNames;
import com.jwebmp.core.htmlbuilder.css.measurement.MeasurementCSSImpl;
import com.jwebmp.core.htmlbuilder.css.measurement.MeasurementTypes;
import java.util.List;
import org.apache.commons.text.StringEscapeUtils;

/** Builds actual JWebMP components; all HTML and CSS output comes from JWebMP. */
public class InventoryRenderer {
    @Inject public InventoryRenderer() { }
    public record Output(String html, String css) { }

    public static final class InventoryCard extends DivSimple<InventoryCard> { }

    public Output render(List<Item> items) {
        InventoryCard card = new InventoryCard();
        card.setID("inventory").setTiny(true).addClass("inventory-card");
        card.getCss().getBackground().setBackgroundColor$(ColourNames.AliceBlue);
        card.getCss().getPadding().setPaddingLeft(new MeasurementCSSImpl(12, MeasurementTypes.Pixels));
        card.getCss().getFont().setFontSize(new MeasurementCSSImpl(16, MeasurementTypes.Pixels));
        try {
            H2<?> title = new H2<>("Inventory");
            title.setID("inventory-title");
            card.add(title);
            if (items.isEmpty()) {
                card.add(new Paragraph<>("No items available").setID("inventory-empty"));
            }
            int index = 0;
            for (Item item : items) {
                DivSimple<?> row = new DivSimple<>();
                row.setID("item-" + index).addClass("inventory-item");
                Paragraph<?> name = new Paragraph<>(StringEscapeUtils.escapeHtml4(item.name == null ? "Unnamed item" : item.name));
                name.setID("item-" + index + "-name");
                name.getCss().getFont().setFontSize(new MeasurementCSSImpl(18, MeasurementTypes.Pixels));
                row.add(name);
                row.add(new Paragraph<>("Quantity: " + item.quantity).setID("item-" + index + "-quantity"));
                row.add(new Paragraph<>("Price: " + item.price).setID("item-" + index + "-price"));
                row.add(new Paragraph<>(StringEscapeUtils.escapeHtml4(String.join(", ", item.tags))).setID("item-" + index + "-tags"));
                card.add(row);
                index++;
            }
            // CSS composition may attach classes, so compose it before rendering HTML.
            String css = card.renderCss(0).toString();
            String html = card.toString(true);
            if (!html.equals(card.toString(true)) || !css.equals(card.renderCss(0).toString()))
                throw new AssertionError("Repeated component rendering changed output");
            return new Output(html, css);
        } finally {
            card.destroy();
            if (!card.getChildren().isEmpty()) throw new AssertionError("Component children not released");
        }
    }
}
