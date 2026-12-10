package ec.com.erre.business.application;

import ec.com.erre.business.domain.LogoImage;
import ec.com.erre.business.domain.port.LogoStorage;
import java.util.Optional;

/** A fake object storage for the use case tests. */
class InMemoryLogoStorage implements LogoStorage {

    private LogoImage logo;

    @Override
    public void save(LogoImage image) {
        logo = image;
    }

    @Override
    public Optional<LogoImage> load() {
        return Optional.ofNullable(logo);
    }

    @Override
    public void delete() {
        logo = null;
    }
}
