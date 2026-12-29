package validation;

import java.util.LinkedHashMap;
import java.util.Map;

public final class BasicVariableValidator
        implements VariableValidator {

    private static final String VARIABLE_PATTERN = "[a-zA-Z][a-zA-Z0-9_]*";

    @Override
    public double validateVariableValue(
            String variableName, double value) {

        if (variableName == null
                || !variableName.matches(VARIABLE_PATTERN)) {
            throw new IllegalArgumentException(
                    "Invalid variable name: " + variableName);
        }

        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(
                    "Value for variable " + variableName
                            + " must be finite.");
        }

        return value;
    }

    public Map<String, Double> validateVariableValues(
            Map<String, Double> values) {

        if (values == null) {
            throw new IllegalArgumentException(
                    "Variable values cannot be null.");
        }

        Map<String, Double> validated = new LinkedHashMap<>();

        for (Map.Entry<String, Double> entry : values.entrySet()) {

            String variable = entry.getKey();
            Double value = entry.getValue();

            if (value == null) {
                throw new IllegalArgumentException(
                        "Missing value for variable: " + variable);
            }

            validated.put(
                    variable,
                    validateVariableValue(variable, value));
        }

        return validated;
    }
}