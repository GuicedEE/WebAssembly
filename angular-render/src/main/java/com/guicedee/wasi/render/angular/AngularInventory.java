// SPDX-License-Identifier: Apache-2.0
package com.guicedee.wasi.render.angular;

import com.guicedee.wasi.experiment.JacksonProbe.Item;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.structures.NgField;
import com.jwebmp.core.base.angular.client.annotations.structures.NgMethod;
import com.jwebmp.core.base.angular.client.annotations.functions.NgOnInit;
import com.jwebmp.core.base.angular.client.annotations.functions.NgOnDestroy;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.html.*;
import com.jwebmp.core.htmlbuilder.css.colours.ColourNames;
import com.jwebmp.core.htmlbuilder.css.measurement.MeasurementCSSImpl;
import com.jwebmp.core.htmlbuilder.css.measurement.MeasurementTypes;
import java.util.List;
import org.apache.commons.text.StringEscapeUtils;

@NgComponent(value="wasi-inventory", standalone=true)
@NgField("count = 0;")
@NgMethod("increment(): void { this.count++; }")
@NgOnInit("this.count = 1;")
@NgOnDestroy("console.log('ANGULAR_PROBE_DESTROYED');")
public final class AngularInventory extends DivSimple<AngularInventory> implements INgComponent<AngularInventory> {
    public AngularInventory(List<Item> items) {
        setID("inventory").setTiny(true);
        getCss().getBackground().setBackgroundColor$(ColourNames.AliceBlue);
        getCss().getPadding().setPaddingLeft(new MeasurementCSSImpl(12, MeasurementTypes.Pixels));
        add(new H2<>("Angular inventory").setID("inventory-title"));
        Button<?,?,?,?,?> button=new Button<>();
        button.setID("increment").setText("Clicks: {{ count }}").addAttribute("(click)","increment()"); add(button);
        if(items.isEmpty()) add(new Paragraph<>("No items available").setID("inventory-empty"));
        for(int i=0;i<items.size();i++) {
            Item item=items.get(i); String id="item-"+i;
            DivSimple<?> row=new DivSimple<>(); row.setID(id).addClass("inventory-item");
            row.add(new Paragraph<>(StringEscapeUtils.escapeHtml4(item.name==null?"Unnamed item":item.name)).setID(id+"-name"));
            row.add(new Paragraph<>("Quantity: "+item.quantity).setID(id+"-quantity"));
            row.add(new Paragraph<>("Price: "+item.price).setID(id+"-price"));
            row.add(new Paragraph<>(StringEscapeUtils.escapeHtml4(String.join(", ",item.tags))).setID(id+"-tags"));
            add(row);
        }
    }
}
