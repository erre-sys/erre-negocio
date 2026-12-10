package ec.com.erre.business.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class LogoImageTest {

    static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n', 1, 2, 3};
    static final byte[] JPEG = {(byte) 0xff, (byte) 0xd8, (byte) 0xff, (byte) 0xe0, 1, 2};
    static final byte[] WEBP = "RIFF\0\0\0\0WEBPVP8 ".getBytes(StandardCharsets.US_ASCII);

    @Test
    void recognizesPngJpegAndWebpByTheirBytes() {
        assertThat(LogoImage.of(PNG).type()).isEqualTo(ImageType.PNG);
        assertThat(LogoImage.of(JPEG).type()).isEqualTo(ImageType.JPEG);
        assertThat(LogoImage.of(WEBP).type()).isEqualTo(ImageType.WEBP);
    }

    @Test
    void rejectsAnythingElseEvenIfItLooksLikeAnImage() {
        var gif = "GIF89a".getBytes(StandardCharsets.US_ASCII);
        var svg = "<svg xmlns=\"http://www.w3.org/2000/svg\"/>".getBytes(StandardCharsets.UTF_8);
        var riffNotWebp = "RIFF\0\0\0\0WAVE".getBytes(StandardCharsets.US_ASCII);

        for (var content : new byte[][] {gif, svg, riffNotWebp, {(byte) 0x89, 'P'}}) {
            assertThatThrownBy(() -> LogoImage.of(content))
                    .isInstanceOfSatisfying(
                            InvalidLogoException.class,
                            error ->
                                    assertThat(error.reason())
                                            .isEqualTo(
                                                    InvalidLogoException.Reason.UNSUPPORTED_TYPE));
        }
    }

    @Test
    void rejectsAnEmptyFileAndOneLargerThanOneMegabyte() {
        var tooLarge = Arrays.copyOf(PNG, LogoImage.MAX_BYTES + 1);

        assertThatThrownBy(() -> LogoImage.of(new byte[0]))
                .isInstanceOfSatisfying(
                        InvalidLogoException.class,
                        error ->
                                assertThat(error.reason())
                                        .isEqualTo(InvalidLogoException.Reason.EMPTY));
        assertThatThrownBy(() -> LogoImage.of(null)).isInstanceOf(InvalidLogoException.class);
        assertThatThrownBy(() -> LogoImage.of(tooLarge))
                .isInstanceOfSatisfying(
                        InvalidLogoException.class,
                        error ->
                                assertThat(error.reason())
                                        .isEqualTo(InvalidLogoException.Reason.TOO_LARGE));
        assertThat(LogoImage.of(Arrays.copyOf(PNG, LogoImage.MAX_BYTES)).content())
                .hasSize(LogoImage.MAX_BYTES);
    }

    @Test
    void itsVersionFollowsItsBytes() {
        var once = LogoImage.of(PNG);
        var again = LogoImage.of(PNG.clone());
        var other = LogoImage.of(JPEG);

        assertThat(once.version()).hasSize(16).matches("[0-9a-f]+").isEqualTo(again.version());
        assertThat(other.version()).isNotEqualTo(once.version());
        assertThat(once).isEqualTo(again).hasSameHashCodeAs(again).isNotEqualTo(other);
        assertThat(once.toString()).contains("PNG", "11 bytes");
    }

    @Test
    void nobodyChangesItsBytesFromOutside() {
        var content = PNG.clone();
        var image = LogoImage.of(content);

        content[9] = 99;
        image.content()[10] = 99;

        assertThat(image.content()).isEqualTo(PNG);
    }

    @Test
    void knowsTheMediaTypeOfEachFormat() {
        assertThat(ImageType.ofMediaType("image/webp")).contains(ImageType.WEBP);
        assertThat(ImageType.ofMediaType("image/gif")).isEmpty();
        assertThat(ImageType.JPEG.mediaType()).isEqualTo("image/jpeg");
    }

    @Test
    void aLogoNeedsItsVersionAndType() {
        assertThatThrownBy(() -> new Logo(" ", ImageType.PNG))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Logo("0123456789abcdef", null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(Logo.of(LogoImage.of(PNG)).type()).isEqualTo(ImageType.PNG);
    }
}
