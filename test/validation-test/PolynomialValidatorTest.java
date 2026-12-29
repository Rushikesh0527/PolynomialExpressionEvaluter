import java.util.ArrayList;
import java.util.List;
import polynomial.validation.PolynomialValidator;
import polynomial.errorhandling.ErrorHandler;
import polynomial.errorhandling.PolynomialException;
import polynomial.errorhandling.ValidationErrorHandler;

/** Standalone tests for exponent limit 0..10 and the shared error-handling API. */
public final class PolynomialValidatorTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        List<String> messages = new ArrayList<>();
        ErrorHandler commonHandler = new ErrorHandler(messages::add);
        ValidationErrorHandler validationHandler = new ValidationErrorHandler(commonHandler);

        expectValid("x^2 + 4");
        expectValid("x^10 + 4");
        expectValid("x^0 + 4");
        expectValid("x^1 + x");
        expectValid("x^2 + 2*x + 1");
        expectValid("x^10 + y^2");
        expectValid("ab + xy");
        expectValid("(x + 1) * (x - 1)");
        expectValid("3.5*x + 2.25");
        expectValid("7");
        expectValid("0");

        expectCode(null, "NULL_INPUT", validationHandler, messages);
        expectCode("   ", "EMPTY_INPUT", validationHandler, messages);
        expectCode("x + @", "INVALID_CHARACTER", validationHandler, messages);
        expectCode("(x + 1", "UNBALANCED_PARENTHESES", validationHandler, messages);
        expectCode("x +", "INVALID_OPERATOR", validationHandler, messages);
        expectCode("x^2^2", "INVALID_EXPONENT", validationHandler, messages);
        expectCode("x^a", "INVALID_EXPONENT", validationHandler, messages);
        expectCode("x^11", "INVALID_EXPONENT", validationHandler, messages);
        expectCode("x^2.5", "INVALID_EXPONENT", validationHandler, messages);
        expectCode("x^-2", "INVALID_EXPONENT", validationHandler, messages);
        expectCode("x/(y+1)", "INVALID_DIVISION", validationHandler, messages);
        expectCode("x/0", "INVALID_DIVISION", validationHandler, messages);
        expectCode("x/y", "INVALID_DIVISION", validationHandler, messages);
        expectCode("X+1", "INVALID_CHARACTER", validationHandler, messages);

        System.out.println("Validation tests: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) System.exit(1);
    }

    private static void expectValid(String expression) {
        try {
            new PolynomialValidator().validate(expression);
            passed++;
            System.out.println("PASS valid: " + expression);
        } catch (PolynomialException ex) {
            failed++;
            System.out.println("FAIL expected valid: " + expression + " -> " + ex.getErrorCode());
        }
    }

    private static void expectCode(String expression, String expected,
                                   ValidationErrorHandler handler, List<String> messages) {
        try {
            new PolynomialValidator().validate(expression);
            failed++;
            System.out.println("FAIL expected " + expected + " for: " + expression);
        } catch (PolynomialException ex) {
            if (expected.equals(ex.getErrorCode())) {
                int before = messages.size();
                handler.handleExpressionError(ex);
                if (messages.size() == before + 1) {
                    passed++;
                    System.out.println("PASS error: " + expected + " for " + expression);
                } else {
                    failed++;
                    System.out.println("FAIL error handler did not send exactly one message for " + expected);
                }
            } else {
                failed++;
                System.out.println("FAIL expected " + expected + " but got " + ex.getErrorCode() + " for " + expression);
            }
        }
    }
}
