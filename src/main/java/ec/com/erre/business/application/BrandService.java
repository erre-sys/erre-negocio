package ec.com.erre.business.application;

import ec.com.erre.business.domain.Brand;
import ec.com.erre.business.domain.Logo;
import ec.com.erre.business.domain.LogoImage;
import ec.com.erre.business.domain.LogoNotFoundException;
import ec.com.erre.business.domain.UnreadableColorException;
import ec.com.erre.business.domain.port.BrandRepository;
import ec.com.erre.business.domain.port.LogoStorage;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Use cases of the brand. Permissions are checked by the REST adapter. */
@Service
@Transactional(readOnly = true)
public class BrandService {

    private final BrandRepository brands;
    private final LogoStorage logos;

    public BrandService(BrandRepository brands, LogoStorage logos) {
        this.brands = brands;
        this.logos = logos;
    }

    /** The brand of the business, or the one of erre until the admin sets it. */
    public Brand get() {
        return brands.find().orElse(Brand.DEFAULT);
    }

    /**
     * Replaces the name and the colors. Every color must be readable with white text. The logo is
     * kept: it changes on its own.
     */
    @Transactional
    public Brand update(BrandChanges changes) {
        var unreadable = changes.unreadableColors();
        if (!unreadable.isEmpty()) {
            throw new UnreadableColorException(unreadable);
        }
        return brands.save(changes.toBrand().withLogo(get().logo()));
    }

    /**
     * Replaces the logo: PNG, JPEG or WebP up to 1 MB, checked by its real type. If the business
     * never set its brand, the logo goes with the brand of erre.
     */
    @Transactional
    public Brand changeLogo(byte[] content) {
        var image = LogoImage.of(content);
        logos.save(image);
        return brands.save(get().withLogo(Logo.of(image)));
    }

    /** The brand goes back to having no logo. */
    @Transactional
    public Brand removeLogo() {
        var brand = get();
        if (brand.logo() == null) {
            return brand;
        }
        logos.delete();
        return brands.save(brand.withLogo(null));
    }

    /** The file of the logo; not found when the brand has none. */
    public LogoImage logo() {
        if (get().logo() == null) {
            throw new LogoNotFoundException();
        }
        return logos.load().orElseThrow(LogoNotFoundException::new);
    }
}
