package validation;

import errorhandling.PolynomialException;

public final class PolynomialValidator {
    private static final String ALLOWED = "[a-zA-Z0-9_+*/^().\\-\\s]+";
    private static final String VARIABLE = "[a-zA-Z][a-zA-Z0-9_]*";

    public void validate(String expression) throws PolynomialException {
        if (expression == null) {
            throw new PolynomialException("NULL_INPUT");
        }
        if (expression.trim().isEmpty()) {
            throw new PolynomialException("EMPTY_INPUT");
        }
        if (!expression.matches(ALLOWED)) {
            throw new PolynomialException("INVALID_CHARACTER");
        }

        Parser parser = new Parser(expression.replaceAll("\\s+", ""));
        parser.parseExpression();
        if (!parser.atEnd()) {
            throw new PolynomialException("INVALID_SYNTAX");
        }
    }

    private static final class Parser {
        private final String s;
        private int i;

        Parser(String s) {
            this.s = s;
        }

        boolean atEnd() {
            return i >= s.length();
        }

        void parseExpression() throws PolynomialException {
            parseTerm();
            while (!atEnd() && (peek() == '+' || peek() == '-')) {
                i++;
                parseTerm();
            }
        }

        void parseTerm() throws PolynomialException {
            parseFactor();
            while (!atEnd()) {
                char c = peek();
                if (c == '*' || c == '/') {
                    i++;
                    int start = i;
                    parseFactor();
                    if (c == '/' && containsVariable(s.substring(start, i))) {
                        throw new PolynomialException("INVALID_DIVISION");
                    }
                    if (c == '/' && isZero(s.substring(start, i))) {
                        throw new PolynomialException("INVALID_DIVISION");
                    }
                } else if (startsImplicitFactor(c)) {
                    // Adjacent factors such as 2x or (x+1)y mean multiplication.
                    parseFactor();
                } else {
                    break;
                }
            }
        }

        void parseFactor() throws PolynomialException {
            if (atEnd())
                throw new PolynomialException("INVALID_SYNTAX");
            if (peek() == '+' || peek() == '-') {
                i++;
                parseFactor();
                return;
            }
            parsePrimary();
            if (!atEnd() && peek() == '^') {
                i++;
                if (atEnd() || !Character.isDigit(peek())) {
                    throw new PolynomialException("INVALID_EXPONENT");
                }
                int start = i;
                while (!atEnd() && Character.isDigit(peek()))
                    i++;
                String expText = s.substring(start, i);
                int exponent;
                try {
                    exponent = Integer.parseInt(expText);
                } catch (NumberFormatException ex) {
                    throw new PolynomialException("INVALID_EXPONENT", ex);
                }
                if (exponent < 0 || exponent > 2) {
                    throw new PolynomialException("DEGREE_EXCEEDED");
                }
                if (!atEnd() && (peek() == '.' || Character.isLetter(peek()) || peek() == '(')) {
                    throw new PolynomialException("INVALID_EXPONENT");
                }
            }
        }

        void parsePrimary() throws PolynomialException {
            if (atEnd())
                throw new PolynomialException("INVALID_SYNTAX");
            char c = peek();
            if (c == '(') {
                i++;
                parseExpression();
                if (atEnd() || peek() != ')')
                    throw new PolynomialException("UNBALANCED_PARENTHESES");
                i++;
                return;
            }
            if (Character.isDigit(c) || c == '.') {
                parseNumber();
                return;
            }
            if (Character.isLetter(c) || c == '_') {
                int start = i++;
                while (!atEnd() && (Character.isLetterOrDigit(peek()) || peek() == '_'))
                    i++;
                String name = s.substring(start, i);
                if (!name.matches(VARIABLE))
                    throw new PolynomialException("INVALID_SYNTAX");
                return;
            }
            throw new PolynomialException("INVALID_SYNTAX");
        }

        void parseNumber() throws PolynomialException {
            int start = i;
            boolean digit = false;
            while (!atEnd() && Character.isDigit(peek())) {
                i++;
                digit = true;
            }
            if (!atEnd() && peek() == '.') {
                i++;
                while (!atEnd() && Character.isDigit(peek())) {
                    i++;
                    digit = true;
                }
            }
            if (!digit)
                throw new PolynomialException("INVALID_SYNTAX");
            if (!atEnd() && (Character.isLetter(peek()) || peek() == '_')) {
                // Allows implicit multiplication, e.g. 2x.
                return;
            }
            try {
                double value = Double.parseDouble(s.substring(start, i));
                if (!Double.isFinite(value))
                    throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                throw new PolynomialException("INVALID_SYNTAX", ex);
            }
        }

        boolean startsImplicitFactor(char c) {
            return Character.isLetter(c) || c == '_' || c == '(';
        }

        char peek() {
            return s.charAt(i);
        }

        boolean containsVariable(String text) {
            return text.matches(".*[a-zA-Z_].*");
        }

        boolean isZero(String text) {
            try {
                return Double.parseDouble(text) == 0.0;
            } catch (NumberFormatException ex) {
                return false;
            }
        }
    }
}
