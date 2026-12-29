package io;

import errorhandling.PolynomialException;

/** Supplies a numeric value for a variable. */
@FunctionalInterface
public interface VariableInputProvider {
    double getVariableValue(String variableName) throws PolynomialException;
}
