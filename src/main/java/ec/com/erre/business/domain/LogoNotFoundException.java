package ec.com.erre.business.domain;

/** The brand has no logo. */
public class LogoNotFoundException extends RuntimeException {

    public LogoNotFoundException() {
        super("The brand has no logo");
    }
}
