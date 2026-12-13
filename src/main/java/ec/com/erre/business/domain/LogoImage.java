package ec.com.erre.business.domain;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;

/**
 * The logo of the brand as a file: PNG, JPEG or WebP, up to 1 MB (ADR 0032). Its version is a hash
 * of its bytes, so it changes whenever the image changes and serves as ETag and to bust caches.
 */
public record LogoImage(byte[] content, ImageType type) {

    public static final int MAX_BYTES = 1024 * 1024;

    public LogoImage {
        content = content.clone();
    }

    /** Checks the file: not empty, not too large, and an accepted image by its real type. */
    public static LogoImage of(byte[] content) {
        if (content == null || content.length == 0) {
            throw new InvalidLogoException(InvalidLogoException.Reason.EMPTY);
        }
        if (content.length > MAX_BYTES) {
            throw new InvalidLogoException(InvalidLogoException.Reason.TOO_LARGE);
        }
        var type =
                ImageType.detect(content)
                        .orElseThrow(() ->
                                new InvalidLogoException(
                                        InvalidLogoException.Reason.UNSUPPORTED_TYPE));
        return new LogoImage(content, type);
    }

    @Override
    public byte[] content() {
        return content.clone();
    }

    /** 16 hex characters of the SHA-256 of the bytes. */
    public String version() {
        try {
            var digest = MessageDigest.getInstance("SHA-256").digest(content);
            return HexFormat.of().formatHex(digest, 0, 8);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is always available", e);
        }
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof LogoImage image
                && type == image.type
                && Arrays.equals(content, image.content);
    }

    @Override
    public int hashCode() {
        return 31 * Arrays.hashCode(content) + type.hashCode();
    }

    @Override
    public String toString() {
        return "LogoImage[" + type + ", " + content.length + " bytes, " + version() + "]";
    }
}
