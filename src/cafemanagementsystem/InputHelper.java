package cafemanagementsystem;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Locale;

public class InputHelper {
    private static final BufferedReader READER =
            new BufferedReader(new InputStreamReader(System.in));

    private InputHelper() {
    }

    public static String readLine(String prompt) {
        return readLine(prompt, false);
    }

    public static String readLine(String prompt, boolean allowEmpty) {
        while (true) {
            System.out.print(prompt);
            try {
                String input = READER.readLine();
                if (input == null) {
                    System.out.println("\nInput ended. Closing the system.");
                    System.exit(0);
                }
                input = input.trim();
                if (allowEmpty || !input.isEmpty()) {
                    return input;
                }
                System.out.println("Please enter a value.");
            } catch (IOException exception) {
                System.out.println("Input could not be read. Closing the system.");
                System.exit(0);
            }
        }
    }

    public static int readInt(String prompt, int minimum, int maximum) {
        while (true) {
            String input = readLine(prompt);
            try {
                int value = Integer.parseInt(input);
                if (value >= minimum && value <= maximum) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Please enter a whole number from " + minimum
                    + " to " + maximum + ".");
        }
    }

    public static double readDouble(String prompt, double minimum, double maximum) {
        while (true) {
            String input = readLine(prompt);
            try {
                double value = Double.parseDouble(input);
                if (Double.isFinite(value) && value >= minimum && value <= maximum) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Please enter a number from " + minimum
                    + " to " + maximum + ".");
        }
    }

    public static boolean readYesNo(String prompt) {
        while (true) {
            String input = readLine(prompt).toLowerCase(Locale.ROOT);
            if (input.equals("y") || input.equals("yes")) {
                return true;
            }
            if (input.equals("n") || input.equals("no")) {
                return false;
            }
            System.out.println("Please enter y or n.");
        }
    }

    public static boolean containsIgnoreCase(String text, String keyword) {
        return text.toLowerCase(Locale.ROOT)
                .contains(keyword.toLowerCase(Locale.ROOT));
    }

    public static boolean equalsIgnoreCase(String first, String second) {
        return first.trim().equalsIgnoreCase(second.trim());
    }

    public static String money(double amount) {
        if (Math.abs(amount - Math.round(amount)) < 0.005) {
            return String.format(Locale.US, "PKR %,.0f", amount);
        }
        return String.format(Locale.US, "PKR %,.2f", amount);
    }
}
