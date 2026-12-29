package conversion;

import java.util.List;

import common.CommonFunction;
import common.CommonTokenizer;
import errorhandling.ConversionErrorHandler;
import errorhandling.ErrorHandler;
import errorhandling.PolynomialException;

public final class Normalisation {
    private final ConversionErrorHandler errorHandler;

    public Normalisation(ErrorHandler commonHandler) {
        if (commonHandler == null) {
            throw new IllegalArgumentException("ErrorHandler cannot be null.");
        }
        this.errorHandler = new ConversionErrorHandler(commonHandler);
    }

    public String normalize(String expression) {
        try {
            if (expression == null) {
                throw new PolynomialException("NULL_INPUT");
            }
            String input = expression.replaceAll("\\s+", "");
            if (input.isEmpty()) {
                throw new PolynomialException("EMPTY_INPUT");
            }

            List<String> tokens = CommonTokenizer.tokenize(input);
            validateTokens(tokens);

            StringBuilder out = new StringBuilder();
            for (int i = 0; i < tokens.size(); i++) {
                String token = tokens.get(i);

                if (CommonFunction.isVariable(token)) {
                    out.append(token);
                    if (i + 1 < tokens.size() && tokens.get(i + 1).equals("^")) {
                        if (i + 2 >= tokens.size() || !tokens.get(i + 2).matches("\\d+")) {
                            throw new PolynomialException("EXPONENT_NORMALIZATION_FAILED");
                        }
                        int exponent;
                        try {
                            exponent = Integer.parseInt(tokens.get(i + 2));
                        } catch (NumberFormatException ex) {
                            throw new PolynomialException("EXPONENT_NORMALIZATION_FAILED", ex);
                        }
                        if (exponent < 0 || exponent > 2) {
                            throw new PolynomialException("INVALID_EXPONENT");
                        }
                        out.append("^").append(exponent);
                        i += 2;
                    } else {
                        out.append("^1");
                    }
                } else {
                    out.append(token);
                }

                if (i + 1 < tokens.size() && implicitMultiplicationNeeded(tokens, i)) {
                    out.append("*");
                }
            }
            return out.toString();

        } catch (PolynomialException e) {
            errorHandler.handleError(e);
            return "";
        }
    }

    private boolean implicitMultiplicationNeeded(List<String> tokens, int i) {
        String current = tokens.get(i);
        String next = tokens.get(i + 1);
        boolean left = CommonFunction.isVariable(current) || CommonFunction.isNumber(current) || current.equals(")");
        boolean right = CommonFunction.isVariable(next) || next.equals("(");
        return left && right;
    }

    private void validateTokens(List<String> tokens) throws PolynomialException {
        if (tokens.isEmpty())
            throw new PolynomialException("EMPTY_INPUT");
        int balance = 0;
        String previous = "";
        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);
            if (token.equals("("))
                balance++;
            if (token.equals(")")) {
                balance--;
                if (balance < 0)
                    throw new PolynomialException("PARENTHESIS_PROCESSING_ERROR");
                if (previous.isEmpty() || previous.equals("(") || CommonFunction.isOperator(previous)) {
                    throw new PolynomialException("INVALID_SYNTAX");
                }
            }
            if (token.equals("^")) {
                if (previous.isEmpty()
                        || !(CommonFunction.isVariable(previous) || CommonFunction.isNumber(previous)
                                || previous.equals(")"))
                        || i + 1 >= tokens.size() || !tokens.get(i + 1).matches("\\d+")) {
                    throw new PolynomialException("EXPONENT_NORMALIZATION_FAILED");
                }
            } else if (CommonFunction.isOperator(token) && !token.equals("^")) {
                if (previous.isEmpty() || previous.equals("(") || CommonFunction.isOperator(previous)) {
                    if (!((token.equals("+") || token.equals("-"))
                            && (previous.isEmpty() || previous.equals("(") || CommonFunction.isOperator(previous)))) {
                        throw new PolynomialException("INVALID_SYNTAX");
                    }
                }
            }
            previous = token;
        }
        if (balance != 0)
            throw new PolynomialException("PARENTHESIS_PROCESSING_ERROR");
        if (CommonFunction.isOperator(tokens.get(tokens.size() - 1))) {
            throw new PolynomialException("INCOMPLETE_CONVERSION");
        }
    }

}
