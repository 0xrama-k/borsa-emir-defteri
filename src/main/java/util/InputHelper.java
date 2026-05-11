package util;

import java.util.Scanner;

public class InputHelper {
    private final Scanner scanner;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    public int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("L\u00fctfen ge\u00e7erli bir tam say\u0131 girin.");
            }
        }
    }

    public int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("De\u011fer 0'dan b\u00fcy\u00fck olmal\u0131d\u0131r.");
        }
    }

    public double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value > 0) {
                    return value;
                }
                System.out.println("De\u011fer 0'dan b\u00fcy\u00fck olmal\u0131d\u0131r.");
            } catch (NumberFormatException exception) {
                System.out.println("L\u00fctfen ge\u00e7erli bir ondal\u0131kl\u0131 say\u0131 girin.");
            }
        }
    }

    public String readNonBlankString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Giri\u015f bo\u015f olamaz.");
        }
    }
}
