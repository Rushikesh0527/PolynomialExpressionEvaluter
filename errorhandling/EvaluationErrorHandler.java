package errorhandling;

import io.OutputHandler;

/** Module handler for evaluation errors. */
public class EvaluationErrorHandler extends ErrorHandler {

    public EvaluationErrorHandler() {
        super();
    }

    public EvaluationErrorHandler(ErrorHandler common) {
        super(outputOf(common));
    }

    public EvaluationErrorHandler(OutputHandler outputHandler) {
        super(outputHandler);
    }

    @Override
    protected String lookup(String code) {
        switch (code) {
            case "EMPTY_STACK":        return "Invalid expression: the evaluation stack is empty.";
            case "INVALID_POSTFIX_E":  return "Invalid postfix expression.";
            case "UNDEFINED_VARIABLE": return "A value was not provided for a variable.";
            case "MATH_ERROR":         return "Mathematical error while evaluating the expression.";
            default:                   return super.lookup(code);
        }
    }

    @Override
    protected String defaultMessage() {
        return "An unexpected evaluation error occurred.";
    }
}
