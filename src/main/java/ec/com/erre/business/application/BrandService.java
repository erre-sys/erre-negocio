package ec.com.erre.business.application;

import ec.com.erre.business.domain.Brand;
import ec.com.erre.business.domain.UnreadableColorException;
import ec.com.erre.business.domain.port.BrandRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Use cases of the brand. Permissions are checked by the REST adapter. */
@Service
@Transactional(readOnly = true)
public class BrandService {

    private final BrandRepository brands;

    public BrandService(BrandRepository brands) {
        this.brands = brands;
    }

    /** The brand of the business, or the one of erre until the admin sets it. */
    public Brand get() {
        return brands.find().orElse(Brand.DEFAULT);
    }

    /** Replaces the brand. Every color must be readable with white text. */
    @Transactional
    public Brand update(BrandChanges changes) {
        var unreadable = changes.unreadableColors();
        if (!unreadable.isEmpty()) {
            throw new UnreadableColorException(unreadable);
        }
        return brands.save(changes.toBrand());
    }
}
