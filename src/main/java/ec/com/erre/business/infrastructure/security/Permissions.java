package ec.com.erre.business.infrastructure.security;

import java.util.Map;
import java.util.Set;

/**
 * Permissions checked by the API, and the realm roles (Keycloak, realm erre) that grant them. The
 * mapping lives in the service, so changing what a role can do is a reviewed code change. Reading
 * the brand needs no permission: it is public (the login shows it before anyone signs in).
 */
public final class Permissions {

    public static final String BRAND_UPDATE = "brand:update";

    private static final Map<String, Set<String>> BY_ROLE =
            Map.of(
                    "ADMIN", Set.of(BRAND_UPDATE),
                    "CAJERO", Set.of(),
                    "VENDEDOR", Set.of());

    private Permissions() {}

    /** Permissions granted by a realm role; none for an unknown role. Role names are exact. */
    public static Set<String> grantedBy(String role) {
        return BY_ROLE.getOrDefault(role, Set.of());
    }
}
