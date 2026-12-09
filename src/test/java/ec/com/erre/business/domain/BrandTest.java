package ec.com.erre.business.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class BrandTest {

    private static final Color DARK = new Color("#7c2d12");
    private static final Color LIGHT = new Color("#fde68a");

    @Test
    void theDefaultIsTheBrandOfErre() {
        assertThat(Brand.DEFAULT.name()).isEqualTo("erre");
        assertThat(Brand.DEFAULT.primary().hex()).isEqualTo("#0f766e");
        assertThat(Brand.DEFAULT.secondary()).isNull();
        assertThat(Brand.DEFAULT.audit()).isNull();
    }

    @Test
    void needsANameUpToSixtyCharacters() {
        var tooLong = "x".repeat(Brand.NAME_MAX + 1);

        assertThatThrownBy(() -> new Brand(null, DARK, null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Brand("  ", DARK, null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Brand(tooLong, DARK, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void needsAPrimaryColor() {
        assertThatThrownBy(() -> new Brand("Al Vacío", null, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void everyColorMustBeReadableWithWhiteText() {
        assertThatThrownBy(() -> new Brand("Al Vacío", LIGHT, null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Brand("Al Vacío", DARK, LIGHT, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Brand("Al Vacío", DARK, null, LIGHT))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void givesEachColorByWhichItIs() {
        var secondary = new Color("#1e3a8a");
        var tertiary = new Color("#4c1d95");
        var brand = new Brand("Al Vacío", DARK, secondary, tertiary);

        assertThat(brand.color(BrandColor.PRIMARY)).isEqualTo(DARK);
        assertThat(brand.color(BrandColor.SECONDARY)).isEqualTo(secondary);
        assertThat(brand.color(BrandColor.TERTIARY)).isEqualTo(tertiary);
    }
}
