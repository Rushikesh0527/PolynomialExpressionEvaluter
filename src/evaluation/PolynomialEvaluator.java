package evaluation;

import io.ConsoleVariableInputProvider;
import io.VariableInputProvider;
import validation.BasicVariableValidator;
import validation.VariableValidator;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import common.CommonFunction;
import errorhandling.PolynomialException;

/** Evaluates whitespace-separated postfix expressions. */
public final class PolynomialEvaluator {
    private final VariableInputProvider inputProvider;
    private final VariableValidator variableValidator;

    public PolynomialEvaluator(VariableInputProvider inputProvider,
            VariableValidator variableValidator) {
        if (inputProvider == null || variableValidator == null) {
            throw new IllegalArgumentException("Input provider and validator are required.");
        }
        this.inputProvider = inputProvider;
        this.variableValidator = variableValidator;
    }

    public double evaluate(String postfixExpression) throws PolynomialException {
        if (postfixExpression == null || postfixExpression.isBlank()) {
            throw new PolynomialException("INVALID_POSTFIX_E");
        }
        String[] tokens = postfixExpression.trim().split("\\s+");
        validatePostfix(tokens);

        Set<String> variables = VariableExtractor.extractVariables(tokens);
        Map<String, Double> values = new HashMap<>();

        Map<String, Double> suppliedValues;

        if (inputProvider instanceof ConsoleVariableInputProvider) {
            suppliedValues = ((ConsoleVariableInputProvider) inputProvider)
                    .getVariableValues(variables);
        } else {
            suppliedValues = new HashMap<>();

            for (String variable : variables) {
                suppliedValues.put(
                        variable,
                        inputProvider.getVariableValue(variable));
            }
        }

        // Map<String, Double> values;

        if (variableValidator instanceof BasicVariableValidator) {
            values = ((BasicVariableValidator) variableValidator)
                    .validateVariableValues(suppliedValues);
        } else {
            values = new HashMap<>();

            for (Map.Entry<String, Double> entry : suppliedValues.entrySet()) {
                values.put(
                        entry.getKey(),
                        variableValidator.validateVariableValue(
                                entry.getKey(), entry.getValue()));
            }
        }

        EvaluationStack stack = new EvaluationStack();
        for (String token : tokens) {
            if (CommonFunction.isNumber(token)) {
                stack.push(Double.parseDouble(token));
            } else if (CommonFunction.isOperator(token)) {
                double right = stack.pop();
                double left = stack.pop();
                stack.push(calculate(left, right, token));
            } else if (CommonFunction.isVariable(token)) {
                Double value = values.get(token);
                if (value == null)
                    throw new PolynomialException("UNDEFINED_VARIABLE");
                stack.push(value);
            } else {
                throw new PolynomialException("INVALID_POSTFIX_E");
            }
        }
        if (stack.size() != 1)
            throw new PolynomialException("INVALID_POSTFIX_E");
        return stack.pop();
    }

    private void validatePostfix(String[] tokens) throws PolynomialException {
        int depth = 0;
        for (String token : tokens) {
            if (CommonFunction.isNumber(token) || CommonFunction.isVariable(token)) {
                depth++;
            } else if (CommonFunction.isOperator(token)) {
                if (depth < 2)
                    throw new PolynomialException("INVALID_POSTFIX_E");
                depth--;
            } else {
                throw new PolynomialException("INVALID_POSTFIX_E");
            }
        }
        if (depth != 1)
            throw new PolynomialException("INVALID_POSTFIX_E");
    }

    private double calculate(
            double left, double right, String operator)
            throws PolynomialException {

        switch (operator) {
            case "+":
                return left + right;

            case "-":
                return left - right;

            case "*":
                return left * right;

            case "/":
                if (right == 0.0) {
                    throw new PolynomialException("MATH_ERROR");
                }
                return left / right;

            case "^":
                double result = Math.pow(left, right);

                if (!Double.isFinite(result)) {
                    throw new PolynomialException("MATH_ERROR");
                }

                return result;

            default:
                throw new PolynomialException(
                        "INVALID_POSTFIX_E");
        }
    }

}
