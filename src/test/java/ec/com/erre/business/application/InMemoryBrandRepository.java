package ec.com.erre.business.application;

import ec.com.erre.business.domain.Brand;
import ec.com.erre.business.domain.port.BrandRepository;
import java.util.Optional;

/** A fake repository for the use case tests: no Spring, no database. */
class InMemoryBrandRepository implements BrandRepository {

    private Brand brand;

    @Override
    public Optional<Brand> find() {
        return Optional.ofNullable(brand);
    }

    @Override
    public Brand save(Brand brand) {
        this.brand = brand;
        return brand;
    }
}
