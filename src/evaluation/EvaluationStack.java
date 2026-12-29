package evaluation;

import errorhandling.PolynomialException;

import java.util.ArrayDeque;
import java.util.Deque;

/** Stack wrapper used by postfix evaluation. */
public final class EvaluationStack {
    private final Deque<Double> values = new ArrayDeque<>();

    public void push(double value) {
        values.push(value);
    }

    public double pop() throws PolynomialException {
        if (values.isEmpty())
            throw new PolynomialException("EMPTY_STACK");
        return values.pop();
    }

    public int size() {
        return values.size();
    }

    public boolean isEmpty() {
        return values.isEmpty();
    }
}
