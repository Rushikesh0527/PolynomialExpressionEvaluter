package common;

import java.util.regex.Pattern;

public final class CommonFunction {
  private static final Pattern VARIABLE_PATTERN = Pattern.compile("[a-zA-Z][a-zA-Z0-9_]*");

  // Utility class: object creation is not required.
  private CommonFunction() {
  }

  // 1. Check whether a string is null or blank.
  public static boolean isNullOrBlank(String value) {
    return value == null || value.trim().isEmpty();
  }

  // 2. Check whether a number is finite.
  public static boolean isFinite(double value) {
    return !Double.isNaN(value)
        && !Double.isInfinite(value);
  }

  public static boolean isOperand(String token) {
    return isVariable(token) || isNumber(token);
  }

  /** Checks for a single-letter variable used by conversion/normalization. */
  public static boolean isVariable(String token) {
    return token != null && token.length() == 1 && Character.isLetter(token.charAt(0));
  }

  /** Checks for a variable name used by evaluation. */
  public static boolean isVariableName(String token) {
    return token != null && VARIABLE_PATTERN.matcher(token).matches()
        && !token.equalsIgnoreCase("NaN") && !token.equalsIgnoreCase("Infinity");
  }

  public static boolean isNumber(String token) {
    if (token == null || token.isBlank())
      return false;
    try {
      return Double.isFinite(Double.parseDouble(token));
    } catch (NumberFormatException ex) {
      return false;
    }
  }

  public static boolean isOperator(String token) {
    return "+".equals(token) || "-".equals(token) || "*".equals(token)
        || "/".equals(token) || "^".equals(token);
  }

  // 3. Return a trimmed string or throw an exception.
  public static String requireNonBlank(
      String value,
      String errorMessage) {

    if (isNullOrBlank(value)) {
      throw new IllegalArgumentException(errorMessage);
    }

    return value.trim();
  }
}