package ec.com.erre.business.infrastructure.in.rest;

import ec.com.erre.business.domain.Brand;
import ec.com.erre.business.domain.Color;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * The brand as the API returns it (contract: {@code Brand}). Public, so it carries nothing but the
 * name, the colors and which logo it has: no audit, no ids.
 *
 * @param logoVersion null without logo; it changes with the image, so clients add it to the address
 *     of the logo ({@code brand/logo?v=…}) and never show an old one
 */
record BrandResponse(
        String name,
        String primaryColor,
        String secondaryColor,
        String tertiaryColor,
        String logoVersion) {

    static BrandResponse from(Brand brand) {
        return new BrandResponse(
                brand.name(),
                brand.primary().hex(),
                hex(brand.secondary()),
                hex(brand.tertiary()),
                brand.logo() == null ? null : brand.logo().version());
    }

    /** Changes whenever the content changes, so browsers can ask "has it changed?". */
    String etag() {
        try {
            var content =
                    String.join(
                            "|", name, primaryColor, secondaryColor, tertiaryColor, logoVersion);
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
