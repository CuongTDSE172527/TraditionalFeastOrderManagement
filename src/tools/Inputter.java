package tools;
import java.util.Scanner;

// Utility class for handling user input from the console
public class Inputter {
    // Scanner for reading input
    private final Scanner sc = new Scanner(System.in);

    /**
     * Prompts the user for a string input
     */
    public String getString(String msg) {
        System.out.print(msg);
        return sc.nextLine().trim();
    }

    /**
     * Prompts the user for an integer input, with validation
     */
    public int getInt(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                String s = sc.nextLine().trim();
                return Integer.parseInt(s);
            } catch (NumberFormatException ex) {
                System.out.println("Invalid integer. Try again.");
            }
        }
    }

    /**
     * Prompts the user for input matching a pattern, with optional empty value
     */
    public String inputLoop(String msg, String pattern, boolean allowEmpty, String oldValue){
        while (true){
            System.out.print(msg);
            String s = sc.nextLine().trim();
            if (s.isEmpty() && allowEmpty) return oldValue;
            if (s.isEmpty() && !allowEmpty){
                System.out.println("Input cannot be empty. Try again!");
                continue;
            }
            if (tools.Acceptable.isValid(s, pattern)) return s;
            System.out.println("Invalid input. Try again!");
        }
    }
}
