import errorhandling.*;
import src.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Self-checking test suite for the Error Handling module.
 * Run it and it prints PASS or FAIL for every test case, then a final summary.
 * Expected messages are written out here independently of the handler code.
 */
public class ErrorHandlingTestSuite {

    private static int passed = 0;
    private static int failed = 0;
    private static final List<String> failures = new ArrayList<>();

    /**
     * A handler action that receives an exception (e.g.
     * validation::handleExpressionError).
     */
    interface Action {
        void run(PolynomialException e);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /**
     * Test one code through one handler, expecting exactly one message equal to
     * expected.
     */
    private static void testCode(String section, String code, String expected, HandlerFactory factory) {
        List<String> out = new ArrayList<>();
        ErrorHandler common = new ErrorHandler(out::add);
        Action action = factory.create(common);
        action.run(new PolynomialException(code));

        String name = section + " | " + code;
        if (out.size() != 1) {
            report(name, false, "expected exactly 1 message, got " + out.size() + " " + out);
        } else if (!expected.equals(out.get(0))) {
            report(name, false, "expected \"" + expected + "\" but got \"" + out.get(0) + "\"");
        } else {
            report(name, true, null);
        }
    }

    /** Creates an Action wired to a given common handler. */
    interface HandlerFactory {
        Action create(ErrorHandler common);
    }

    private static void check(String name, boolean condition, String failMessage) {
        report(name, condition, condition ? null : failMessage);
    }

    private static void report(String name, boolean ok, String detail) {
        if (ok) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name + "  -> " + detail);
            failures.add(name);
        }
    }

    private static void section(String title) {
        System.out.println();
        System.out.println("=== " + title + " ===");
    }

    // ------------------------------------------------------------------
    // Test data: {code, expected message}
    // ------------------------------------------------------------------

    private static final String[][] COMMON = {
            { "NULL_INPUT", "No expression was entered." },
            { "EMPTY_INPUT", "Please enter a polynomial expression." },
            { "MISSING_VARIABLE_VALUE", "A value is missing for a variable." },
            { "NON_NUMERIC_VALUE", "A variable value must be a number." },
    };

    private static final String[][] VALIDATION_EXPRESSION = {
            { "INVALID_CHARACTER", "The expression contains an unsupported character." },
            { "INVALID_SYNTAX", "The expression syntax is invalid." },
            { "UNBALANCED_PARENTHESES", "The expression has unbalanced parentheses." },
            { "INVALID_OPERATOR", "An operator is missing or in the wrong place." },
            { "INVALID_EXPONENT", "The exponent is invalid or not supported." },
            { "DEGREE_EXCEEDED", "The polynomial degree must be 2 or less." },
            { "NOT_POLYNOMIAL", "The expression is not a supported polynomial." },
            { "INVALID_DIVISION", "Division is not supported in this expression." },
            { "NORMALIZATION_FAILED", "The expression could not be normalized." },
    };

    private static final String[][] VALIDATION_VARIABLE = {
            { "EMPTY_VARIABLE_VALUE", "A variable value cannot be empty." },
            { "NON_FINITE_VALUE", "A variable value must be a finite number." },
            { "UNEXPECTED_VARIABLE", "A value was given for a variable not in the expression." },
    };

    private static final String[][] CONVERSION = {
            { "IMPLICIT_MULTIPLICATION_FAILED", "Implicit multiplication could not be processed." },
            { "EXPONENT_NORMALIZATION_FAILED", "A variable exponent could not be processed." },
            { "OPERATOR_PRECEDENCE_ERROR", "Operator precedence could not be handled." },
            { "ASSOCIATIVITY_ERROR", "Operator associativity could not be handled." },
            { "PARENTHESIS_PROCESSING_ERROR", "Parentheses could not be processed." },
            { "STACK_PROCESSING_ERROR", "The operator stack could not be processed." },
            { "POSTFIX_CONVERSION_FAILED", "The expression could not be converted to postfix." },
            { "INCOMPLETE_CONVERSION", "Conversion ended with unprocessed operators." },
    };

    private static final String[][] EVALUATION = {
            { "EMPTY_STACK", "Evaluation tried to read an empty stack." },
            { "ARITHMETIC_ERROR", "An arithmetic operation failed." },
            { "STACK_NOT_EMPTY", "Evaluation finished with extra values left on the stack." },
            { "INVALID_PATTERN_SYNTAX", "A pattern used during evaluation is invalid." },
            { "NUMBER_FORMAT_ERROR", "A value could not be read as a number." },
            { "LEXICAL_AMBIGUITY", "The expression contains an ambiguous token." },
    };

    private static final String[][] INPUT_OUTPUT = {
            { "INPUT_READ_FAILED", "The expression could not be read." },
            { "VARIABLE_VALUE_READ_FAILED", "A variable value could not be read." },
    };

    // ------------------------------------------------------------------
    // Main
    // ------------------------------------------------------------------

    public static void main(String[] args) {
        System.out.println("ERROR HANDLING MODULE - TEST SUITE");

        // ---- 1. PolynomialException ----
        section("1. PolynomialException");
        PolynomialException simple = new PolynomialException("DEGREE_EXCEEDED");
        check("Exception | getErrorCode returns the code",
                "DEGREE_EXCEEDED".equals(simple.getErrorCode()), "got " + simple.getErrorCode());
        check("Exception | getMessage equals the code",
                "DEGREE_EXCEEDED".equals(simple.getMessage()), "got " + simple.getMessage());
        check("Exception | has no cause when created with a code only",
                simple.getCause() == null, "cause was not null");

        NumberFormatException root = new NumberFormatException("bad number");
        PolynomialException wrapped = new PolynomialException("NUMBER_FORMAT_ERROR", root);
        check("Exception | cause constructor keeps the code",
                "NUMBER_FORMAT_ERROR".equals(wrapped.getErrorCode()), "got " + wrapped.getErrorCode());
        check("Exception | cause constructor keeps the original cause",
                wrapped.getCause() == root, "cause was " + wrapped.getCause());
        check("Exception | is a checked exception (extends Exception, not RuntimeException)",
                !RuntimeException.class.isAssignableFrom(simple.getClass())
                        && Exception.class.isAssignableFrom(simple.getClass()),
                "wrong type");

        boolean caught = false;
        try {
            throw new PolynomialException("EMPTY_STACK");
        } catch (PolynomialException e) {
            caught = "EMPTY_STACK".equals(e.getErrorCode());
        }
        check("Exception | can be thrown and caught with its code intact", caught, "code lost");

        // ---- 2. Common ErrorHandler ----
        section("2. ErrorHandler (common codes)");
        for (String[] t : COMMON) {
            testCode("Common handleError", t[0], t[1], common -> common::handleError);
        }

        section("3. ErrorHandler (getMessage and sendOutput)");
        ErrorHandler plain = new ErrorHandler(m -> {
        });
        for (String[] t : COMMON) {
            check("Common getMessage | " + t[0], t[1].equals(plain.getMessage(t[0])),
                    "got \"" + plain.getMessage(t[0]) + "\"");
        }
        check("Common getMessage | unknown code gives the fallback message",
                "An unexpected error occurred: SOMETHING_NEW".equals(plain.getMessage("SOMETHING_NEW")),
                "got \"" + plain.getMessage("SOMETHING_NEW") + "\"");
        List<String> direct = new ArrayList<>();
        new ErrorHandler(direct::add).sendOutput("hello");
        check("Common sendOutput | passes the exact text to the output function",
                direct.size() == 1 && "hello".equals(direct.get(0)), "got " + direct);

        // ---- 4. Validation ----
        section("4. ValidationErrorHandler - expression errors");
        for (String[] t : VALIDATION_EXPRESSION) {
            testCode("Validation expression", t[0], t[1],
                    common -> new ValidationErrorHandler(common)::handleExpressionError);
        }
        section("5. ValidationErrorHandler - variable errors");
        for (String[] t : VALIDATION_VARIABLE) {
            testCode("Validation variable", t[0], t[1],
                    common -> new ValidationErrorHandler(common)::handleVariableError);
        }

        // ---- 6. Conversion ----
        section("6. ConversionErrorHandler");
        for (String[] t : CONVERSION) {
            testCode("Conversion", t[0], t[1], common -> new ConversionErrorHandler(common)::handleError);
        }

        // ---- 7. Evaluation ----
        section("7. EvaluationErrorHandler");
        for (String[] t : EVALUATION) {
            testCode("Evaluation", t[0], t[1], common -> new EvaluationErrorHandler(common)::handleError);
        }

        // ---- 8. Input/Output ----
        section("8. InputOutputErrorHandler");
        for (String[] t : INPUT_OUTPUT) {
            testCode("InputOutput", t[0], t[1], common -> new InputOutputErrorHandler(common)::handleError);
        }

        // ---- 9. Shared codes fall through every module handler ----
        section("9. Shared codes handled through each module handler (fall-through)");
        for (String[] t : COMMON) {
            testCode("Validation expression -> common", t[0], t[1],
                    common -> new ValidationErrorHandler(common)::handleExpressionError);
            testCode("Validation variable -> common", t[0], t[1],
                    common -> new ValidationErrorHandler(common)::handleVariableError);
            testCode("Conversion -> common", t[0], t[1],
                    common -> new ConversionErrorHandler(common)::handleError);
            testCode("Evaluation -> common", t[0], t[1],
                    common -> new EvaluationErrorHandler(common)::handleError);
            testCode("InputOutput -> common", t[0], t[1],
                    common -> new InputOutputErrorHandler(common)::handleError);
        }

        // ---- 10. Unknown and wrong-handler codes ----
        section("10. Unknown codes and wrong handler (safety net)");
        String unknown = "An unexpected error occurred: SOMETHING_NEW";
        testCode("Unknown code | Validation expression", "SOMETHING_NEW", unknown,
                common -> new ValidationErrorHandler(common)::handleExpressionError);
        testCode("Unknown code | Validation variable", "SOMETHING_NEW", unknown,
                common -> new ValidationErrorHandler(common)::handleVariableError);
        testCode("Unknown code | Conversion", "SOMETHING_NEW", unknown,
                common -> new ConversionErrorHandler(common)::handleError);
        testCode("Unknown code | Evaluation", "SOMETHING_NEW", unknown,
                common -> new EvaluationErrorHandler(common)::handleError);
        testCode("Unknown code | InputOutput", "SOMETHING_NEW", unknown,
                common -> new InputOutputErrorHandler(common)::handleError);
        testCode("Unknown code | common", "SOMETHING_NEW", unknown,
                common -> common::handleError);

        testCode("Wrong handler | Conversion code sent to Evaluation", "POSTFIX_CONVERSION_FAILED",
                "An unexpected error occurred: POSTFIX_CONVERSION_FAILED",
                common -> new EvaluationErrorHandler(common)::handleError);
        testCode("Wrong handler | Evaluation code sent to Conversion", "EMPTY_STACK",
                "An unexpected error occurred: EMPTY_STACK",
                common -> new ConversionErrorHandler(common)::handleError);
        testCode("Wrong handler | Validation expression code sent to variable method", "DEGREE_EXCEEDED",
                "An unexpected error occurred: DEGREE_EXCEEDED",
                common -> new ValidationErrorHandler(common)::handleVariableError);
        testCode("Wrong handler | Validation variable code sent to expression method", "EMPTY_VARIABLE_VALUE",
                "An unexpected error occurred: EMPTY_VARIABLE_VALUE",
                common -> new ValidationErrorHandler(common)::handleExpressionError);
        testCode("Case sensitive | lower-case code is not recognised", "empty_stack",
                "An unexpected error occurred: empty_stack",
                common -> new EvaluationErrorHandler(common)::handleError);

        // ---- 11. End-to-end: throw -> catch -> handle ----
        section("11. End-to-end flow (throw, catch, handle, display)");
        List<String> screen = new ArrayList<>();
        ErrorHandler common = new ErrorHandler(screen::add);
        EvaluationErrorHandler evaluation = new EvaluationErrorHandler(common);
        try {
            throw new PolynomialException("EMPTY_STACK");
        } catch (PolynomialException e) {
            evaluation.handleError(e);
        }
        check("End-to-end | thrown code reaches the display exactly once with the right text",
                screen.size() == 1 && "Evaluation tried to read an empty stack.".equals(screen.get(0)),
                "screen shows " + screen);

        screen.clear();
        ValidationErrorHandler validation = new ValidationErrorHandler(common);
        try {
            try {
                Integer.parseInt("abc");
            } catch (NumberFormatException nfe) {
                throw new PolynomialException("NON_NUMERIC_VALUE", nfe);
            }
        } catch (PolynomialException e) {
            validation.handleVariableError(e);
        }
        check("End-to-end | wrapped NumberFormatException ends as the shared message",
                screen.size() == 1 && "A variable value must be a number.".equals(screen.get(0)),
                "screen shows " + screen);

        // ---- 12. Coverage count ----
        section("12. Coverage");
        int total = COMMON.length + VALIDATION_EXPRESSION.length + VALIDATION_VARIABLE.length
                + CONVERSION.length + EVALUATION.length + INPUT_OUTPUT.length;
        check("Coverage | all 32 defined error codes are tested", total == 32, "tested " + total);

        // ---- Summary ----
        System.out.println();
        System.out.println("==================================================");
        System.out.println("TOTAL: " + (passed + failed) + "   PASSED: " + passed + "   FAILED: " + failed);
        if (failed == 0) {
            System.out.println("RESULT: ALL TESTS PASSED");
        } else {
            System.out.println("RESULT: SOME TESTS FAILED");
            for (String f : failures) {
                System.out.println("  - " + f);
            }
        }
        System.out.println("==================================================");
        System.exit(failed == 0 ? 0 : 1);
    }
}
