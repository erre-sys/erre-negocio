package ec.com.erre.business.domain;

/**
 * That the brand has a logo, and which one: its version (hash of the bytes) and its type. The bytes
 * live in the object storage, not here.
 */
public record Logo(String version, ImageType type) {

    public Logo {
        if (version == null || version.isBlank() || type == null) {
            throw new IllegalArgumentException("Logo version and type are required");
        }
    }

    public static Logo of(LogoImage image) {
        return new Logo(image.version(), image.type());
    }
}
