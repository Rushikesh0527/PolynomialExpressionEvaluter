package io;

public class OutputHandler {
    public void sendOutput(String message) {
        if (message == null || message.trim().isEmpty()) {
            System.out.println("Output: No message to display. ");
            return;
        }
        System.out.println(message);
    }

    public void displayResult(double result) {
        System.out.println("Result = " + result);
    }

    public void displayException(String exceptionMessage) {
        if (exceptionMessage == null || exceptionMessage.trim().isEmpty()) {
            System.out.println("Exception: An unexpected error occurred.");
            return;
        }
        System.out.println("Exception: " + exceptionMessage);
    }
}
