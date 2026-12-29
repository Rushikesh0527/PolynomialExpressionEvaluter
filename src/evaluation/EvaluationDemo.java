package evaluation;

import errorhandling.ErrorHandler;
import errorhandling.EvaluationErrorHandler;
import errorhandling.PolynomialException;
import io.ConsoleVariableInputProvider;
import io.OutputHandler;
import validation.BasicVariableValidator;
import java.util.Scanner;

/** Standalone demo; does not depend on the conversion module. */
public final class EvaluationDemo {
    private EvaluationDemo() {
    }

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            OutputHandler output = new OutputHandler();
            EvaluationErrorHandler errors = new EvaluationErrorHandler(new ErrorHandler(output));
            PolynomialEvaluator evaluator = new PolynomialEvaluator(
                    new ConsoleVariableInputProvider(scanner), new BasicVariableValidator());
            String postfix = "2 x 2 ^ * 3 y * + 5 -";
            output.sendOutput("Postfix expression: " + postfix);
            try {
                output.displayResult(evaluator.evaluate(postfix));
            } catch (PolynomialException exception) {
                errors.handleError(exception);
            } catch (IllegalArgumentException exception) {
                output.displayException(exception.getMessage());
            }
        }
    }
}
