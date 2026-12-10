package ec.com.erre.business.domain;

/** The file sent as logo is empty, too large or not an accepted image. */
public class InvalidLogoException extends RuntimeException {

    /** Why the logo was rejected. */
    public enum Reason {
        EMPTY,
        TOO_LARGE,
        UNSUPPORTED_TYPE
    }

    private final Reason reason;

    public InvalidLogoException(Reason reason) {
        super("Invalid logo: " + reason);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
