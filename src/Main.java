import java.util.Scanner;

import conversion.Normalisation;
import conversion.InfixToPostfix;

import validation.PolynomialValidator;
import validation.BasicVariableValidator;

import evaluation.PolynomialEvaluator;

import io.ConsoleVariableInputProvider;
import io.OutputHandler;

import errorhandling.ErrorHandler;
import errorhandling.PolynomialException;
import errorhandling.EvaluationErrorHandler;

public class Main {

    public static void main(String[] args) {

        OutputHandler output = new OutputHandler();
        ErrorHandler commonHandler = new ErrorHandler(output);

        EvaluationErrorHandler evaluationErrors = new EvaluationErrorHandler(commonHandler);

        PolynomialValidator validator = new PolynomialValidator();
        InfixToPostfix converter = new InfixToPostfix(commonHandler);
        Normalisation normalisation = new Normalisation(commonHandler);

        try (Scanner scanner = new Scanner(System.in)) {

            while (true) {

                output.sendOutput(
                        "\nEnter polynomial expression (or 'exit' to quit):");

                String expression = scanner.nextLine();

                if (expression.trim().equalsIgnoreCase("exit")) {
                    output.sendOutput("Program closed.");
                    break;
                }

                try {
                    // 1. Validation
                    validator.validate(expression);

                    // 2. Normalization
                    String normalized = normalisation.normalize(expression);

                    // 3. Infix to postfix
                    String postfix = converter.infixToPost(normalized);

                    PolynomialEvaluator evaluator = new PolynomialEvaluator(
                            new ConsoleVariableInputProvider(scanner),
                            new BasicVariableValidator());

                    double result = evaluator.evaluate(postfix);
                    output.displayResult(result);

                } catch (PolynomialException e) {
                    commonHandler.handleError(e);

                } catch (IllegalArgumentException e) {
                    output.displayException(e.getMessage());

                } catch (ArithmeticException e) {
                    output.displayException(
                            "Mathematical error: " + e.getMessage());
                }
                // After success or error, the loop asks for a new expression.
            }
        }
    }
}
//
// //
