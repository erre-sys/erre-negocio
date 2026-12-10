package ec.com.erre.business.domain;

/**
 * The brand of the business: what the app and the login show. One per installation (erre is
 * installed once per business). Every color must be readable with white text.
 *
 * @param primary required
 * @param secondary optional
 * @param tertiary optional
 * @param logo optional; the file lives in the object storage
 * @param audit who created and changed it; null for the default brand or one not stored yet
 */
public record Brand(
        String name, Color primary, Color secondary, Color tertiary, Logo logo, Audit audit) {

    public static final int NAME_MAX = 60;

    /** What everyone sees until the admin sets the brand: the colors of erre. */
    public static final Brand DEFAULT = new Brand("erre", new Color("#0f766e"), null, null);

    public Brand {
        if (name == null || name.isBlank() || name.length() > NAME_MAX) {
            throw new IllegalArgumentException(
                    "Brand name is required, up to " + NAME_MAX + " characters");
        }
        if (primary == null) {
            throw new IllegalArgumentException("Primary color is required");
        }
        for (var color : new Color[] {primary, secondary, tertiary}) {
            if (color != null && !color.readableWithWhiteText()) {
                throw new IllegalArgumentException(
                        "Color is not readable with white text: " + color.hex());
            }
        }
    }

    /** A brand not stored yet and without logo, so it has no audit. */
    public Brand(String name, Color primary, Color secondary, Color tertiary) {
        this(name, primary, secondary, tertiary, null, null);
    }

    /** The same brand with another logo (null to remove it), to be stored. */
    public Brand withLogo(Logo newLogo) {
        return new Brand(name, primary, secondary, tertiary, newLogo, null);
    }

    public Color color(BrandColor which) {
        return switch (which) {
            case PRIMARY -> primary;
            case SECONDARY -> secondary;
            case TERTIARY -> tertiary;
        };
    }
}
