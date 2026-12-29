package errorhandling;

import io.OutputHandler;

/**
 * Common error handler and PARENT of the four module handlers.
 *
 * ENCAPSULATION: outputHandler is private; it is reached only through sendOutput().
 * ABSTRACTION  : callers pass an error code and get a message. How the code is
 *                looked up is hidden inside lookup() / getMessage().
 * INHERITANCE  : ValidationErrorHandler, ConversionErrorHandler, EvaluationErrorHandler and
 *                InputOutputErrorHandler extend this class and reuse all of it.
 * POLYMORPHISM : each child overrides lookup() and defaultMessage(); handleError() then
 *                behaves differently depending on the real object.
 */
public class ErrorHandler {

    private final OutputHandler outputHandler;

    public ErrorHandler() {
        this(new OutputHandler());
    }

    public ErrorHandler(OutputHandler outputHandler) {
        if (outputHandler == null) {
            throw new IllegalArgumentException("OutputHandler cannot be null.");
        }
        this.outputHandler = outputHandler;
    }

    /** Show the message for an exception. Same steps for every handler. */
    public void handleError(PolynomialException exception) {
        sendOutput(getMessage(exception == null ? null : exception.getErrorCode()));
    }

    public void sendOutput(String message) {
        outputHandler.sendOutput(message);
    }

    /** Error code -> message. Never returns null. */
    public String getMessage(String code) {
        if (code == null) {
            return defaultMessage();
        }
        String message = lookup(code);
        return message != null ? message : "An unexpected error occurred: " + code;
    }

    /** Overridden by module handlers. Returns null when the code is not known. */
    protected String lookup(String code) {
        switch (code) {
            case "NULL_INPUT":             return "No expression was entered.";
            case "EMPTY_INPUT":            return "Please enter a polynomial expression.";
            case "MISSING_VARIABLE_VALUE": return "A value is missing for a variable.";
            case "NON_NUMERIC_VALUE":      return "A variable value must be a number.";
            case "NON_FINITE_VALUE":       return "A variable value must be finite.";
            default:                       return null;
        }
    }

    /** Message used when the exception or its code is missing. */
    protected String defaultMessage() {
        return "An unexpected error occurred.";
    }

    /** Lets a module handler share the output of a common handler. */
    protected static OutputHandler outputOf(ErrorHandler common) {
        if (common == null) {
            throw new IllegalArgumentException("ErrorHandler cannot be null.");
        }
        return common.outputHandler;
    }
}
