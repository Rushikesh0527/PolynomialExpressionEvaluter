package conversion;

import java.util.Scanner;

import errorhandling.ErrorHandler;
import io.OutputHandler;

public final class ConversionDemo {

  private ConversionDemo() {
  }

  public static void main(String[] args) {

    OutputHandler output = new OutputHandler();
    ErrorHandler commonHandler = new ErrorHandler(output);

    Normalisation normalisation = new Normalisation(commonHandler);

    InfixToPostfix converter = new InfixToPostfix(commonHandler);

    try (Scanner scanner = new Scanner(System.in)) {

      String expression = "2x^2+3";

      output.sendOutput("Input: " + expression);

      // Step 1: Normalize
      String normalized = normalisation.normalize(expression);

      if (normalized == null || normalized.isEmpty()) {
        output.displayException("Normalization failed.");
        return;
      }

      output.sendOutput("Normalized: " + normalized);

      // Step 2: Convert to postfix
      String postfix = converter.infixToPost(normalized);

      if (postfix == null || postfix.isEmpty()) {
        output.displayException("Postfix conversion failed.");
        return;
      }

      output.sendOutput("Postfix: " + postfix);

    }
  }
}