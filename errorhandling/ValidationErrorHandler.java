package errorhandling;

import io.OutputHandler;

/** Module handler for validation errors. Inherits everything from ErrorHandler. */
public class ValidationErrorHandler extends ErrorHandler {

    public ValidationErrorHandler() {
        super();
    }

    public ValidationErrorHandler(ErrorHandler common) {
        super(outputOf(common));
    }

    public ValidationErrorHandler(OutputHandler outputHandler) {
        super(outputHandler);
    }

    /** Kept so existing callers still compile. */
    public void handleExpressionError(PolynomialException exception) {
        handleError(exception);
    }

    /** Kept so existing callers still compile. */
    public void handleVariableError(PolynomialException exception) {
        handleError(exception);
    }

    @Override
    protected String lookup(String code) {
        switch (code) {
            case "INVALID_CHARACTER":      return "Expression contains an unsupported character.";
            case "INVALID_SYNTAX":         return "Expression syntax is invalid.";
            case "UNBALANCED_PARENTHESES":
            case "MISMATCHED_PARENTHESES": return "Parentheses are not balanced.";
            case "INVALID_OPERATOR":       return "Expression contains an invalid operator.";
            case "INVALID_EXPONENT":       return "Exponent is invalid. Use an exponent of 0, 1, or 2.";
            case "DEGREE_EXCEEDED":        return "Only polynomial terms of degree 0, 1, or 2 are supported.";
            case "NOT_POLYNOMIAL":         return "The expression is not a supported polynomial.";
            case "INVALID_DIVISION":       return "Division is allowed only by a non-zero constant.";
            case "NORMALIZATION_FAILED":   return "The expression could not be normalized.";
            case "EMPTY_VARIABLE_VALUE":
            case "MISSING_VARIABLE_VALUE": return "Please enter a value for the variable.";
            case "NON_FINITE_VALUE":       return "Variable value must be finite.";
            case "UNEXPECTED_VARIABLE":    return "Unexpected variable name.";
            default:                       return super.lookup(code);
        }
    }

    @Override
    protected String defaultMessage() {
        return "An unexpected validation error occurred.";
    }
}
