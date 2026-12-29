package errorhandling;

/**
 * The one exception type used by every module.
 *
 * INHERITANCE : extends Exception, so it can be thrown and caught like any exception.
 * ENCAPSULATION: errorCode is private and final; it can be read but never changed.
 * POLYMORPHISM : toString() overrides Throwable.toString().
 */
public class PolynomialException extends Exception {
    private static final long serialVersionUID = 1L;

    private final String errorCode;

    public PolynomialException(String errorCode) {
        super(errorCode);
        this.errorCode = errorCode;
    }

    public PolynomialException(String errorCode, Throwable cause) {
        super(errorCode, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }

    @Override
    public String toString() {
        return "PolynomialException[" + errorCode + "]";
    }
}
