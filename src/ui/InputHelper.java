package src.ui;

import java.util.Scanner;

/**
 * Kelas bantu untuk membaca masukan pengguna dari terminal secara aman menggunakan {@link Scanner}.
 * Seluruh method membaca baris penuh dengan {@code nextLine()} agar terhindar dari kesalahan
 * {@code InputMismatchException} maupun sisa karakter baris baru (newline) di buffer input.
 */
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

    // Membaca bilangan bulat secara aman dalam rentang [min, max] (inklusif) hingga masukan valid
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

    // Membaca teks String tidak kosong secara aman dari pengguna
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

    // Mengajukan pertanyaan konfirmasi Ya/Tidak (menerima Y/YES atau N/NO, tidak peka huruf besar/kecil)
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

    // Meminta konfirmasi dua kali berturut-turut dan hanya mengembalikan true jika keduanya Ya
    public boolean doubleConfirm(String firstPrompt, String secondPrompt) {
        boolean firstChoice = confirmYesNo(firstPrompt);
        if (!firstChoice) {
            return false;
        }
        return confirmYesNo(secondPrompt);
    }

    // Menjeda layar hingga pemain menekan Enter sebelum tampilan dibersihkan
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
