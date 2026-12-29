package errorhandling;

import io.OutputHandler;

/** Module handler for normalisation and infix-to-postfix errors. */
public class ConversionErrorHandler extends ErrorHandler {

    public ConversionErrorHandler() {
        super();
    }

    public ConversionErrorHandler(ErrorHandler common) {
        super(outputOf(common));
    }

    public ConversionErrorHandler(OutputHandler outputHandler) {
        super(outputHandler);
    }

    @Override
    protected String lookup(String code) {
        switch (code) {
            case "IMPLICIT_MULTIPLICATION_FAILED": return "Implicit multiplication could not be processed.";
            case "EXPONENT_NORMALIZATION_FAILED":  return "A variable exponent could not be processed.";
            case "OPERATOR_PRECEDENCE_ERROR":      return "Operator precedence could not be handled.";
            case "ASSOCIATIVITY_ERROR":            return "Operator associativity could not be handled.";
            case "PARENTHESIS_PROCESSING_ERROR":   return "Parentheses could not be processed.";
            case "STACK_PROCESSING_ERROR":         return "The operator stack could not be processed.";
            case "POSTFIX_CONVERSION_FAILED":      return "The expression could not be converted to postfix.";
            case "INCOMPLETE_CONVERSION":          return "Conversion ended with unprocessed operators.";
            case "INVALID_TOKEN":                  return "The expression contains an invalid token.";
            case "INVALID_SYNTAX":                 return "The expression syntax is invalid.";
            default:                               return super.lookup(code);
        }
    }

    @Override
    protected String defaultMessage() {
        return "An unexpected conversion error occurred.";
    }
}
