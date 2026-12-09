package ec.com.erre.business.domain;

import java.util.Map;

/** One or more brand colors are too light for white text (contrast below 4.5:1). */
public class UnreadableColorException extends RuntimeException {

    private final transient Map<BrandColor, Color> colors;

    public UnreadableColorException(Map<BrandColor, Color> colors) {
        super("Colors not readable with white text: " + colors);
        this.colors = Map.copyOf(colors);
    }

    /** The unreadable colors, by which of the three they are. */
    public Map<BrandColor, Color> colors() {
        return colors;
    }
}
