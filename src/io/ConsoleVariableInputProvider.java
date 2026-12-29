
package io;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Scanner;

import errorhandling.PolynomialException;

public final class ConsoleVariableInputProvider
        implements VariableInputProvider {

    private final Scanner scanner;

    public ConsoleVariableInputProvider(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException(
                    "Scanner cannot be null.");
        }
        this.scanner = scanner;
    }

    @Override
    public double getVariableValue(String variableName)
            throws PolynomialException {

        Map<String, Double> values = getVariableValues(Set.of(variableName));

        return values.get(variableName);
    }

    public Map<String, Double> getVariableValues(
            Set<String> variables) throws PolynomialException {

        Map<String, Double> values = new LinkedHashMap<>();

        for (String variable : variables) {
            System.out.print("Enter value for " + variable + ": ");

            if (!scanner.hasNextLine()) {
                throw new PolynomialException(
                        "MISSING_VARIABLE_VALUE");
            }

            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                throw new PolynomialException(
                        "MISSING_VARIABLE_VALUE");
            }

            try {
                double value = Double.parseDouble(input);

                if (!Double.isFinite(value)) {
                    throw new PolynomialException(
                            "NON_FINITE_VALUE");
                }

                values.put(variable, value);

            } catch (NumberFormatException e) {
                throw new PolynomialException(
                        "NON_NUMERIC_VALUE", e);
            }
        }

        return values;
    }
}