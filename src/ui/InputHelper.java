package src.ui;

import java.io.IOException;
import java.util.Scanner;

import org.jline.terminal.Attributes;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;
import org.jline.utils.NonBlockingReader;

public class InputHelper {
    private static Scanner sharedScanner = new Scanner(System.in);
    private static Terminal terminal;
    private Scanner scanner;

    // Initializes the shared JLine system terminal
    public static void initTerminal() {
        if (terminal == null) {
            try {
                terminal = TerminalBuilder.builder().system(true).build();
            } catch (IOException e) {
                System.out.println("Warning: Could not initialize JLine terminal: " + e.getMessage());
            }
        }
    }

    // Returns the shared JLine terminal, initializing it lazily if needed
    public static Terminal getTerminal() {
        if (terminal == null) {
            initTerminal();
        }
        return terminal;
    }

    // Cleanly closes the shared JLine terminal when the game exits
    public static void closeTerminal() {
        if (terminal != null) {
            try {
                terminal.close();
            } catch (IOException e) {
                // Ignore terminal close errors
            }
            terminal = null;
        }
    }

    // Reads and discards any queued keypresses from JLine's NonBlockingReader
    public static void drainJLineBuffer(NonBlockingReader reader) {
        if (reader == null) {
            return;
        }
        try {
            int ch = reader.read(1);
            while (ch != NonBlockingReader.READ_EXPIRED && ch != NonBlockingReader.EOF) {
                ch = reader.read(1);
            }
        } catch (IOException e) {
            // Ignore input drain errors
        }
    }

    // Restores saved terminal attributes safely
    public static void restoreAttributes(Terminal term, Attributes originalAttributes) {
        if (term != null && originalAttributes != null) {
            term.setAttributes(originalAttributes);
        }
    }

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

    // Drains any leftover keystrokes from System.in
    public static void clearInputBuffer() {
        try {
            while (System.in.available() > 0) {
                System.in.read();
            }
        } catch (IOException e) {
            // Ignore input drain errors
        }
    }

    // Pauses the screen until the player presses Enter.
    // Note: readInt(), readString(), and confirmYesNo() all use nextLine(),
    // so no leftover newline remains in the input buffer.
    public static void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        System.out.flush();
        if (sharedScanner.hasNextLine()) {
            sharedScanner.nextLine();
        }
    }

    // Waits briefly so the player stops spamming Enter and can read the result,
    // clears any leftover keystrokes, then prompts to press Enter to continue.
    public static void pressEnterToContinueAfterDelay(int delayMs) {
        if (delayMs > 0) {
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        clearInputBuffer();
        pressEnterToContinue();
    }

    public void close() {
        if (scanner != null) {
            scanner.close();
        }
    }
}
