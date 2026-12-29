package evaluation;

import errorhandling.PolynomialException;
import io.VariableInputProvider;
import org.junit.jupiter.api.Test;
import validation.BasicVariableValidator;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for PolynomialEvaluator.
 *
 * These tests assume:
 * - PolynomialEvaluator(VariableInputProvider, VariableValidator) exists.
 * - evaluate(String) returns double and throws PolynomialException for evaluation errors.
 * - postfix tokens are separated by whitespace.
 * - exponentiation supports the tested exponents.
 */
class PolynomialEvaluatorTest {

    private PolynomialEvaluator evaluatorWith(Map<String, Double> values) {
        VariableInputProvider provider = variableName -> {
            Double value = values.get(variableName);
            if (value == null) {
                throw new PolynomialException("UNDEFINED_VARIABLE");
            }
            return value;
        };

        return new PolynomialEvaluator(provider, new BasicVariableValidator());
    }

    @Test
    void evaluatesNumberOnlyExpression() throws Exception {
        assertEquals(7.0, evaluatorWith(Map.of()).evaluate("3 4 +"), 0.000001);
    }

    @Test
    void evaluatesLinearExpression() throws Exception {
        Map<String, Double> values = new HashMap<>();
        values.put("x", 5.0);

        assertEquals(13.0,
                evaluatorWith(values).evaluate("2 x 1 ^ * 3 +"),
                0.000001);
    }

    @Test
    void evaluatesQuadraticExpression() throws Exception {
        Map<String, Double> values = new HashMap<>();
        values.put("x", 2.0);

        assertEquals(9.0,
                evaluatorWith(values).evaluate("x 2 ^ 2 x * + 1 +"),
                0.000001);
    }

    @Test
    void evaluatesTwoVariableExpression() throws Exception {
        Map<String, Double> values = new HashMap<>();
        values.put("x", 10.0);
        values.put("y", 20.0);

        assertEquals(255.0,
                evaluatorWith(values).evaluate("2 x 2 ^ * 3 y * + 5 -"),
                0.000001);
    }

    @Test
    void rejectsNullPostfixExpression() {
        assertThrows(PolynomialException.class,
                () -> evaluatorWith(Map.of()).evaluate(null));
    }

    @Test
    void rejectsBlankPostfixExpression() {
        assertThrows(PolynomialException.class,
                () -> evaluatorWith(Map.of()).evaluate("   "));
    }

    @Test
    void rejectsInvalidPostfixExpression() {
        assertThrows(PolynomialException.class,
                () -> evaluatorWith(Map.of()).evaluate("2 +"));
    }

    @Test
    void rejectsUndefinedVariable() {
        assertThrows(PolynomialException.class,
                () -> evaluatorWith(Map.of()).evaluate("x 2 *"));
    }

    @Test
    void rejectsDivisionByZero() {
        assertThrows(PolynomialException.class,
                () -> evaluatorWith(Map.of()).evaluate("5 0 /"));
    }

    @Test
    void rejectsUnsupportedExponentIfRestrictedToZeroOneTwo() {
        Map<String, Double> values = new HashMap<>();
        values.put("x", 2.0);

        assertThrows(PolynomialException.class,
                () -> evaluatorWith(values).evaluate("x 5 ^"));
    }
}
