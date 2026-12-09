package ec.com.erre.business.domain.port;

import ec.com.erre.business.domain.Brand;
import java.util.Optional;

/** Where the brand is stored. Implemented by the infrastructure. */
public interface BrandRepository {

    /** Empty until the admin sets the brand for the first time. */
    Optional<Brand> find();

    /** Creates the brand or replaces it. */
    Brand save(Brand brand);
}
