package common;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CommonTokenizer {

  private static final Pattern TOKEN_PATTERN = Pattern.compile(
      "\\d+(?:\\.\\d+)?(?:[eE][+-]?\\d+)?"
          + "|\\.\\d+(?:[eE][+-]?\\d+)?"
          + "|[a-zA-Z]"
          + "|[+\\-*/^()]");

  private CommonTokenizer() {
  }

  public static List<String> tokenize(String expression) {

    if (CommonFunction.isNullOrBlank(expression)) {
      throw new IllegalArgumentException(
          "Expression cannot be empty.");
    }

    List<String> tokens = new ArrayList<>();
    Matcher matcher = TOKEN_PATTERN.matcher(expression);

    int position = 0;

    while (matcher.find()) {

      // Reject any unsupported characters between tokens.
      String skipped = expression.substring(
          position, matcher.start());

      if (!skipped.trim().isEmpty()) {
        throw new IllegalArgumentException(
            "Invalid character near: " + skipped);
      }

      tokens.add(matcher.group());
      position = matcher.end();
    }

    // Check any remaining characters at the end.
    if (!expression.substring(position).trim().isEmpty()) {
      throw new IllegalArgumentException(
          "Invalid character near: "
              + expression.substring(position));
    }

    return tokens;
  }
}