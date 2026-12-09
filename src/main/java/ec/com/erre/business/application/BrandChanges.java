package ec.com.erre.business.application;

import ec.com.erre.business.domain.Brand;
import ec.com.erre.business.domain.BrandColor;
import ec.com.erre.business.domain.Color;
import java.util.EnumMap;
import java.util.Map;

/**
 * The whole brand as the admin sends it: a color left out (null) is removed.
 *
 * @param secondary null for no secondary color
 * @param tertiary null for no tertiary color
 */
public record BrandChanges(String name, Color primary, Color secondary, Color tertiary) {

    /** The colors that white text cannot be read on, in the order of the form. */
    Map<BrandColor, Color> unreadableColors() {
        var unreadable = new EnumMap<BrandColor, Color>(BrandColor.class);
        add(unreadable, BrandColor.PRIMARY, primary);
        add(unreadable, BrandColor.SECONDARY, secondary);
        add(unreadable, BrandColor.TERTIARY, tertiary);
        return unreadable;
    }

    Brand toBrand() {
        return new Brand(name, primary, secondary, tertiary);
    }

    private static void add(Map<BrandColor, Color> unreadable, BrandColor which, Color color) {
        if (color != null && !color.readableWithWhiteText()) {
            unreadable.put(which, color);
        }
    }
}
