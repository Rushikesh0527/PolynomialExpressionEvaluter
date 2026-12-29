package errorhandling;

import io.OutputHandler;

/** Module handler for Input/Output errors. */
public class InputOutputErrorHandler extends ErrorHandler {

    public InputOutputErrorHandler() {
        super();
    }

    public InputOutputErrorHandler(ErrorHandler common) {
        super(outputOf(common));
    }

    public InputOutputErrorHandler(OutputHandler outputHandler) {
        super(outputHandler);
    }

    @Override
    protected String lookup(String code) {
        switch (code) {
            case "INPUT_READ_FAILED":          return "The expression could not be read.";
            case "VARIABLE_VALUE_READ_FAILED": return "A variable value could not be read.";
            default:                           return super.lookup(code);
        }
    }
}
