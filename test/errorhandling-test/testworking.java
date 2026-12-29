
import java.util.Scanner;

import errorhandling.InputOutputErrorHandler;
import errorhandling.PolynomialException;

public class testworking {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        InputOutputErrorHandler handler = new InputOutputErrorHandler();

        System.out.print("Enter a polynomial expression: ");
        String input = sc.nextLine();

        try {
            if (input.trim().isEmpty()) {
                throw new PolynomialException("EMPTY_INPUT");
            }

            System.out.println("Input received: " + input);

        } catch (PolynomialException e) {
            handler.handleError(e);
        }

        sc.close();
    }
}
