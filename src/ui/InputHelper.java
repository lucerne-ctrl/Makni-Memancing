package src.ui;

import java.util.Scanner;

public class InputHelper {
    private Scanner scanner;

    public InputHelper() {
        this.scanner = new Scanner(System.in);
    }

    public InputHelper(Scanner scanner) {
        if (scanner != null) {
            this.scanner = scanner;
        } else {
            this.scanner = new Scanner(System.in);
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

    public void close() {
        if (scanner != null) {
            scanner.close();
        }
    }
}
