package ec.com.erre.business.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ec.com.erre.business.domain.Brand;
import ec.com.erre.business.domain.BrandColor;
import ec.com.erre.business.domain.Color;
import ec.com.erre.business.domain.UnreadableColorException;
import org.junit.jupiter.api.Test;

class BrandServiceTest {

    private static final Color DARK_RED = new Color("#7c2d12");
    private static final Color DARK_BLUE = new Color("#1e3a8a");
    private static final Color LIGHT_YELLOW = new Color("#fde68a");
    private static final Color LIGHT_TEAL = new Color("#14b8a6");

    private final InMemoryBrandRepository repository = new InMemoryBrandRepository();
    private final BrandService service = new BrandService(repository);

    @Test
    void untilTheAdminSetsItTheBrandIsTheOneOfErre() {
        assertThat(service.get()).isEqualTo(Brand.DEFAULT);
    }

    @Test
    void theAdminSetsTheBrand() {
        service.update(new BrandChanges("Al Vacío", DARK_RED, DARK_BLUE, null));

        var brand = service.get();
        assertThat(brand.name()).isEqualTo("Al Vacío");
        assertThat(brand.primary()).isEqualTo(DARK_RED);
        assertThat(brand.secondary()).isEqualTo(DARK_BLUE);
        assertThat(brand.tertiary()).isNull();
    }

    @Test
    void aColorLeftOutIsRemoved() {
        service.update(new BrandChanges("Al Vacío", DARK_RED, DARK_BLUE, null));

        service.update(new BrandChanges("Al Vacío", DARK_RED, null, null));

        assertThat(service.get().secondary()).isNull();
    }

    @Test
    void rejectsEveryUnreadableColorAndStoresNothing() {
        var changes = new BrandChanges("Al Vacío", LIGHT_YELLOW, DARK_BLUE, LIGHT_TEAL);

        assertThatThrownBy(() -> service.update(changes))
                .isInstanceOfSatisfying(
                        UnreadableColorException.class,
                        error ->
                                assertThat(error.colors())
                                        .containsOnlyKeys(BrandColor.PRIMARY, BrandColor.TERTIARY)
                                        .containsEntry(BrandColor.PRIMARY, LIGHT_YELLOW)
                                        .containsEntry(BrandColor.TERTIARY, LIGHT_TEAL));
        assertThat(service.get()).isEqualTo(Brand.DEFAULT);
    }
}
