package ec.com.erre.business.domain;

import java.util.Arrays;
import java.util.Optional;

/**
 * The image formats accepted for the logo (ADR 0032): raster only, never SVG, which can carry
 * scripts. The type comes from the first bytes of the file, not from its name or its header.
 */
public enum ImageType {
    PNG("image/png"),
    JPEG("image/jpeg"),
    WEBP("image/webp");

    private static final byte[] PNG_SIGNATURE = {
        (byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n'
    };
    private static final byte[] JPEG_SIGNATURE = {(byte) 0xff, (byte) 0xd8, (byte) 0xff};

    private final String mediaType;

    ImageType(String mediaType) {
        this.mediaType = mediaType;
    }

    public String mediaType() {
        return mediaType;
    }

    /** The type of an image by its first bytes; empty for anything else. */
    public static Optional<ImageType> detect(byte[] content) {
        if (startsWith(content, PNG_SIGNATURE, 0)) {
            return Optional.of(PNG);
        }
        if (startsWith(content, JPEG_SIGNATURE, 0)) {
            return Optional.of(JPEG);
        }
        // RIFF, four bytes of size, WEBP
        if (startsWith(content, new byte[] {'R', 'I', 'F', 'F'}, 0)
                && startsWith(content, new byte[] {'W', 'E', 'B', 'P'}, 8)) {
            return Optional.of(WEBP);
        }
        return Optional.empty();
    }

    public static Optional<ImageType> ofMediaType(String mediaType) {
        return Arrays.stream(values()).filter(type -> type.mediaType.equals(mediaType)).findFirst();
    }

    private static boolean startsWith(byte[] content, byte[] prefix, int offset) {
        if (content.length < offset + prefix.length) {
            return false;
        }
        return Arrays.equals(content, offset, offset + prefix.length, prefix, 0, prefix.length);
    }
}
