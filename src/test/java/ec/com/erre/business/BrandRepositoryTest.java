package ec.com.erre.business;

import static org.assertj.core.api.Assertions.assertThat;

import ec.com.erre.business.domain.Brand;
import ec.com.erre.business.domain.Color;
import ec.com.erre.business.domain.ImageType;
import ec.com.erre.business.domain.Logo;
import ec.com.erre.business.domain.port.BrandRepository;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

/** The migration and the JPA adapter, against a real PostgreSQL (Testcontainers). */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class BrandRepositoryTest {

    private static final Color DARK_RED = new Color("#7c2d12");
    private static final Color DARK_BLUE = new Color("#1e3a8a");

    @Autowired BrandRepository repository;

    private static void signIn(String username) {
        SecurityContextHolder.getContext()
                .setAuthentication(
                        UsernamePasswordAuthenticationToken.authenticated(
                                username, null, List.of()));
    }

    @AfterEach
    void signOut() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void thereIsNoBrandUntilTheFirstSave() {
        assertThat(repository.find()).isEmpty();
    }

    @Test
    void theFirstSaveCreatesTheBrandWithWhoAndWhen() {
        signIn("eromero");

        var saved = repository.save(new Brand("Al Vacío", DARK_RED, DARK_BLUE, null));

        assertThat(saved.name()).isEqualTo("Al Vacío");
        assertThat(saved.secondary()).isEqualTo(DARK_BLUE);
        assertThat(saved.tertiary()).isNull();
        assertThat(saved.audit().createdBy()).isEqualTo("eromero");
        assertThat(saved.audit().createdAt()).isNotNull();
        assertThat(saved.audit().updatedBy()).isNull();
        assertThat(repository.find()).contains(saved);
    }

    @Test
    void laterSavesReplaceTheSameBrandAndRecordWhoChangedIt() {
        signIn("eromero");
        repository.save(new Brand("Al Vacío", DARK_RED, DARK_BLUE, null));
        signIn("admin2");

        var changed = repository.save(new Brand("Pa' las Papas", DARK_BLUE, null, null));

        assertThat(changed.name()).isEqualTo("Pa' las Papas");
        assertThat(changed.primary()).isEqualTo(DARK_BLUE);
        assertThat(changed.secondary()).isNull();
        assertThat(changed.audit().createdBy()).isEqualTo("eromero");
        assertThat(changed.audit().updatedBy()).isEqualTo("admin2");
        assertThat(changed.audit().updatedAt()).isNotNull();
        assertThat(repository.find()).contains(changed);
    }

    @Test
    void keepsWhichLogoTheBrandHas() {
        var logo = new Logo("0123456789abcdef", ImageType.WEBP);

        repository.save(new Brand("Al Vacío", DARK_RED, null, null).withLogo(logo));

        assertThat(repository.find())
                .hasValueSatisfying(brand -> assertThat(brand.logo()).isEqualTo(logo));
        repository.save(repository.find().orElseThrow().withLogo(null));
        assertThat(repository.find())
                .hasValueSatisfying(brand -> assertThat(brand.logo()).isNull());
    }
}
