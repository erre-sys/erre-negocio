package ec.com.erre.business.infrastructure.in.rest;

/** Formats from the contract, shared by the request validations. */
final class ApiPatterns {

    /** {@code Color}: {@code #rrggbb}, upper or lower case. */
    static final String COLOR = "#[0-9a-fA-F]{6}";

    private ApiPatterns() {}
}
