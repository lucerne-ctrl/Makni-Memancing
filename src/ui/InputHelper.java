package src.ui;

import java.util.Scanner;

public class InputHelper {
    private static Scanner sharedScanner = new Scanner(System.in);
    private Scanner scanner;

    public InputHelper() {
        this.scanner = sharedScanner;
    }

    public InputHelper(Scanner scanner) {
        if (scanner != null) {
            this.scanner = scanner;
            sharedScanner = scanner;
        } else {
            this.scanner = sharedScanner;
        }
    }

    // Safely reads an integer between min and max (inclusive).
    // Repeats until the user enters a valid number in range.
    public int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);

            if (!scanner.hasNextLine()) {
                return min;
            }

            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                } else {
                    System.out.println("Please enter a number between " + min + " and " + max + ".");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid whole number.");
            }
        }
    }

    // Safely reads a non-empty String from the user.
    public String readString(String prompt) {
        while (true) {
            System.out.print(prompt);

            if (!scanner.hasNextLine()) {
                return "";
            }

            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            } else {
                System.out.println("Input cannot be empty. Please try again.");
            }
        }
    }

    // Asks a Yes/No question (accepts Y/YES or N/NO, case-insensitive)
    public boolean confirmYesNo(String prompt) {
        while (true) {
            System.out.print(prompt);

            if (!scanner.hasNextLine()) {
                return false;
            }

            String answer = scanner.nextLine().trim().toUpperCase();
            if (answer.equals("Y") || answer.equals("YES")) {
                return true;
            } else if (answer.equals("N") || answer.equals("NO")) {
                return false;
            } else {
                System.out.println("Invalid input! Please enter Y or N.");
            }
        }
    }

    // Asks for confirmation twice and returns true only if both answers are Yes
    public boolean doubleConfirm(String firstPrompt, String secondPrompt) {
        boolean firstChoice = confirmYesNo(firstPrompt);
        if (!firstChoice) {
            return false;
        }
        return confirmYesNo(secondPrompt);
    }

    // Pauses the screen until the player presses Enter.
    // Note: readInt(), readString(), and confirmYesNo() all use nextLine(),
    // so no leftover newline remains in the input buffer.
    public static void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        if (sharedScanner.hasNextLine()) {
            sharedScanner.nextLine();
        }
    }

    public void close() {
        if (scanner != null) {
            scanner.close();
        }
    }
}
