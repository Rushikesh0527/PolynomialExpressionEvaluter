
package io;

import java.util.NoSuchElementException;
import java.util.Scanner;

public class InputHandler {

    private final Scanner scanner;

    public InputHandler(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException(
                    "Scanner cannot be null.");
        }

        this.scanner = scanner;
    }

    // Takes infix expression and returns it as a String.
    public String getInfixExpression() {

        System.out.println("Enter infix expression: ");

        try {
            return scanner.nextLine();
        } catch (NoSuchElementException | IllegalStateException exception) {
            throw new IllegalStateException(
                    "INPUT_READ_FAILED: Unable to read infix expression.",
                    exception);
        }
    }
}
