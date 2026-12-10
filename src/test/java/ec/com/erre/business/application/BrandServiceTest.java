package ec.com.erre.business.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ec.com.erre.business.domain.Brand;
import ec.com.erre.business.domain.BrandColor;
import ec.com.erre.business.domain.Color;
import ec.com.erre.business.domain.InvalidLogoException;
import ec.com.erre.business.domain.LogoNotFoundException;
import ec.com.erre.business.domain.UnreadableColorException;
import org.junit.jupiter.api.Test;

class BrandServiceTest {

    private static final Color DARK_RED = new Color("#7c2d12");
    private static final Color DARK_BLUE = new Color("#1e3a8a");
    private static final Color LIGHT_YELLOW = new Color("#fde68a");
    private static final Color LIGHT_TEAL = new Color("#14b8a6");

    private final InMemoryBrandRepository repository = new InMemoryBrandRepository();
    private final InMemoryLogoStorage logos = new InMemoryLogoStorage();
    private final BrandService service = new BrandService(repository, logos);

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n', 7};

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

    @Test
    void theLogoGoesWithTheBrandOfErreUntilTheAdminSetsTheirs() {
        var brand = service.changeLogo(PNG);

        assertThat(brand.name()).isEqualTo("erre");
        assertThat(brand.logo().version()).hasSize(16);
        assertThat(service.logo().content()).isEqualTo(PNG);
    }

    @Test
    void changingTheColorsKeepsTheLogo() {
        var version = service.changeLogo(PNG).logo().version();

        service.update(new BrandChanges("Al Vacío", DARK_RED, null, null));

        assertThat(service.get().logo().version()).isEqualTo(version);
    }

    @Test
    void aWrongFileStoresNothing() {
        assertThatThrownBy(() -> service.changeLogo(new byte[] {1, 2, 3}))
                .isInstanceOf(InvalidLogoException.class);
        assertThat(logos.load()).isEmpty();
        assertThat(service.get().logo()).isNull();
    }

    @Test
    void theLogoCanBeRemoved() {
        service.changeLogo(PNG);

        var brand = service.removeLogo();

        assertThat(brand.logo()).isNull();
        assertThat(logos.load()).isEmpty();
        assertThatThrownBy(service::logo).isInstanceOf(LogoNotFoundException.class);
    }

    @Test
    void removingALogoThatIsNotThereChangesNothing() {
        assertThat(service.removeLogo()).isEqualTo(Brand.DEFAULT);
        assertThat(repository.find()).isEmpty();
    }

    @Test
    void aLogoMissingFromTheStorageIsNotFound() {
        service.changeLogo(PNG);
        logos.delete();

        assertThatThrownBy(service::logo).isInstanceOf(LogoNotFoundException.class);
    }
}
