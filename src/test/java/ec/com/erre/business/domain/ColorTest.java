package ec.com.erre.business.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class ColorTest {

    @Test
    void isStoredInLowerCase() {
        assertThat(new Color("#0F766E").hex()).isEqualTo("#0f766e");
    }

    @Test
    void mustLookLikeRrggbb() {
        assertThatThrownBy(() -> new Color(null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Color("0f766e")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Color("#0f766")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Color("#0f766g")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void contrastWithWhiteGoesFromOneToTwentyOne() {
        assertThat(new Color("#ffffff").contrastWithWhite()).isCloseTo(1.0, within(0.01));
        assertThat(new Color("#000000").contrastWithWhite()).isCloseTo(21.0, within(0.01));
    }

    @Test
    void theColorOfErreIsReadableAndALightTealIsNot() {
        var erre = new Color("#0f766e");
        var lightTeal = new Color("#14b8a6");

        assertThat(erre.contrastWithWhite()).isCloseTo(5.47, within(0.01));
        assertThat(erre.readableWithWhiteText()).isTrue();
        assertThat(lightTeal.contrastWithWhite()).isCloseTo(2.49, within(0.01));
        assertThat(lightTeal.readableWithWhiteText()).isFalse();
    }

    @Test
    void darkChannelsUseTheLinearPartOfTheCurve() {
        // #0a0a0a: every channel is below 0.04045, the linear part of sRGB.
        assertThat(new Color("#0a0a0a").contrastWithWhite()).isCloseTo(19.8, within(0.1));
    }
}
