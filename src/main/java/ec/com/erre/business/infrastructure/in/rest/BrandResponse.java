package ec.com.erre.business.infrastructure.in.rest;

import ec.com.erre.business.domain.Brand;
import ec.com.erre.business.domain.Color;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * The brand as the API returns it (contract: {@code Brand}). Public, so it carries nothing but the
 * name and the colors: no audit, no ids.
 */
record BrandResponse(
        String name, String primaryColor, String secondaryColor, String tertiaryColor) {

    static BrandResponse from(Brand brand) {
        return new BrandResponse(
                brand.name(), brand.primary().hex(), hex(brand.secondary()), hex(brand.tertiary()));
    }

    /** Changes whenever the content changes, so browsers can ask "has it changed?". */
    String etag() {
        try {
            var content = String.join("|", name, primaryColor, secondaryColor, tertiaryColor);
            var digest =
                    MessageDigest.getInstance("SHA-256")
                            .digest(content.getBytes(StandardCharsets.UTF_8));
            return "\"" + HexFormat.of().formatHex(digest, 0, 8) + "\"";
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is always available", e);
        }
    }

    private static String hex(Color color) {
        return color == null ? null : color.hex();
    }
}
