package evaluation;

import java.util.LinkedHashSet;
import java.util.Set;

import common.CommonFunction;

/** Extracts distinct variable names in first-appearance order. */
public final class VariableExtractor {

    private VariableExtractor() {
    }

    public static Set<String> extractVariables(String[] tokens) {
        Set<String> variables = new LinkedHashSet<>();
        for (String token : tokens) {
            if (CommonFunction.isVariable(token))
                variables.add(token);
        }
        return variables;
    }

}
