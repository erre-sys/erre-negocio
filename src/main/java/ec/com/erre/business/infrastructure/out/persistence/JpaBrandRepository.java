package ec.com.erre.business.infrastructure.out.persistence;

import ec.com.erre.business.domain.Brand;
import ec.com.erre.business.domain.port.BrandRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** Adapter: implements the domain port with JPA. */
@Repository
class JpaBrandRepository implements BrandRepository {

    private final BrandJpaRepository jpa;

    JpaBrandRepository(BrandJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<Brand> find() {
        return jpa.findById(BrandEntity.ONLY_ID).map(BrandEntity::toDomain);
    }

    /**
     * Changes the stored row, or creates it the first time. Flushes so the audit (filled in when
     * the row reaches the database) is in the result.
     */
    @Override
    public Brand save(Brand brand) {
        var entity = jpa.findById(BrandEntity.ONLY_ID).orElseGet(BrandEntity::new);
        entity.copy(brand);
        return jpa.saveAndFlush(entity).toDomain();
    }
}
