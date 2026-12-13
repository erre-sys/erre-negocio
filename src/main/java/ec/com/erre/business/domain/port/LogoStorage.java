package ec.com.erre.business.domain.port;

import ec.com.erre.business.domain.LogoImage;
import java.util.Optional;

/**
 * Where the file of the logo lives (object storage, ADR 0034). Implemented by the infrastructure.
 */
public interface LogoStorage {

    /** Replaces the logo. */
    void save(LogoImage image);

    /** Empty when there is no logo stored. */
    Optional<LogoImage> load();

    /** Nothing happens when there is no logo. */
    void delete();
}
