package validation;

import java.util.Scanner;

import errorhandling.PolynomialException;

public final class ValidationDemo {

  private ValidationDemo() {
  }

  public static void main(String[] args) {

    PolynomialValidator validator = new PolynomialValidator();

    try (Scanner scanner = new Scanner(System.in)) {

      System.out.print("Enter polynomial expression: ");
      String expression = scanner.nextLine();

      try {
        validator.validate(expression);

        System.out.println(
            "Validation successful: Expression is valid.");

      } catch (PolynomialException e) {
        System.out.println(
            "Validation failed: " + e.getErrorCode());
      }
    }
  }
}