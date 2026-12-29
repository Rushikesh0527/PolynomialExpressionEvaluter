package conversion;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import errorhandling.ConversionErrorHandler;
import common.*;
import errorhandling.ErrorHandler;
import errorhandling.PolynomialException;

public final class InfixToPostfix {
    private final ConversionErrorHandler errorHandler;

    public InfixToPostfix(ErrorHandler commonHandler) {
        if (commonHandler == null) {
            throw new IllegalArgumentException("ErrorHandler cannot be null.");
        }
        this.errorHandler = new ConversionErrorHandler(commonHandler);
    }

    public String infixToPost(String expression) {
        try {
            if (expression == null || expression.trim().isEmpty()) {
                throw new PolynomialException("EMPTY_INPUT");
            }

            List<String> tokens = CommonTokenizer.tokenize(expression.replaceAll("\\s+", ""));
            List<String> postfix = new ArrayList<>();
            Stack<String> operators = new Stack<>();

            for (String token : tokens) {
                if (CommonFunction.isOperand(token)) {
                    postfix.add(token);
                } else if (token.equals("(")) {
                    operators.push(token);
                } else if (token.equals(")")) {
                    boolean foundOpen = false;
                    while (!operators.isEmpty()) {
                        String op = operators.pop();
                        if (op.equals("(")) {
                            foundOpen = true;
                            break;
                        }
                        postfix.add(op);
                    }
                    if (!foundOpen) {
                        throw new PolynomialException("PARENTHESIS_PROCESSING_ERROR");
                    }
                } else if (CommonFunction.isOperator(token)) {
                    while (!operators.isEmpty() && !operators.peek().equals("(")
                            && shouldPop(operators.peek(), token)) {
                        postfix.add(operators.pop());
                    }
                    operators.push(token);
                } else {
                    throw new PolynomialException("INVALID_TOKEN");
                }
            }

            while (!operators.isEmpty()) {
                String op = operators.pop();
                if (op.equals("(")) {
                    throw new PolynomialException("INCOMPLETE_CONVERSION");
                }
                postfix.add(op);
            }

            validatePostfix(postfix);
            return String.join(" ", postfix);

        } catch (PolynomialException e) {
            errorHandler.handleError(e);
            return "";
        }
    }

    private boolean shouldPop(String stack, String current) {
        int sp = precedence(stack), cp = precedence(current);
        if (current.equals("^"))
            return sp > cp; // right associative
        return sp >= cp;
    }

    private int precedence(String operator) {
        switch (operator) {
            case "^":
                return 3;
            case "*":
            case "/":
                return 2;
            case "+":
            case "-":
                return 1;
            default:
                return 0;
        }
    }

    private void validatePostfix(List<String> postfix) throws PolynomialException {
        int depth = 0;
        for (String token : postfix) {
            if (CommonFunction.isOperand(token)) {
                depth++;
            } else if (CommonFunction.isOperator(token)) {
                if (depth < 2)
                    throw new PolynomialException("INVALID_TOKEN");
                depth--;
            }
        }
        if (depth != 1)
            throw new PolynomialException("INVALID_TOKEN");
    }
}
