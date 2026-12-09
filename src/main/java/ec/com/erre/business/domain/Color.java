package ec.com.erre.business.domain;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * A brand color as {@code #rrggbb}, stored in lower case. It knows its contrast with white text
 * (WCAG 2.1), because the app writes white text over the brand colors.
 */
public record Color(String hex) {

    /** WCAG AA for normal text. */
    public static final double MIN_CONTRAST = 4.5;

    private static final Pattern HEX = Pattern.compile("#[0-9a-f]{6}");

    public Color {
        if (hex == null) {
            throw new IllegalArgumentException("Color is required");
        }
        hex = hex.toLowerCase(Locale.ROOT);
        if (!HEX.matcher(hex).matches()) {
            throw new IllegalArgumentException("Color must look like #rrggbb: " + hex);
        }
    }

    /** From 1 (white on white) to 21 (white on black). */
    public double contrastWithWhite() {
        return (1.0 + 0.05) / (luminance() + 0.05);
    }

    public boolean readableWithWhiteText() {
        return contrastWithWhite() >= MIN_CONTRAST;
    }

    /** Relative luminance, WCAG 2.1. */
    private double luminance() {
        return 0.2126 * channel(1) + 0.7152 * channel(3) + 0.0722 * channel(5);
    }

    private double channel(int start) {
        var value = Integer.parseInt(hex.substring(start, start + 2), 16) / 255.0;
        return value <= 0.04045 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
    }
}
