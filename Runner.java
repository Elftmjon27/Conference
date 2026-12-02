import java.util.Scanner;
// Separate class that has main method
/**
 * Runner class for conference program
 * 
 * @author Jonathan
 * @author 11/24/2026
 */
public class Runner {
    /**
     * Starts conference program, prompts the user for total tables, total seats per table (same for each table), and the limit of people from the same company.
     * When prompting the user, will call {@link getUserInt(Scanner, String, int)}. Program only generates one table arrangement.
     * 
     * @param args String array of user input after typing name of program, unused
     */
    public static void main(String args[]) {
        Scanner sc = new Scanner(System.in);
        // Planner test = new Planner(10, 10, 2);
        // Creates planner with User's given total tables amount and total seats per table amount
        Planner p = new Planner(getUserInt(sc, "Total Tables: ", 1), getUserInt(sc, "Total Seats per Table: ", 1), getUserInt(sc, "Limit of people from the same company at a table: ", 0));
    }

    // retuns int from user, uses text as message for what number will be, limit is minimum acceptable value
    /**
     * Prompts the user for desired integer
     * 
     * @param sc Scanner object for the program to use to get user inputs
     * @param text Text shown to user, asking for user to enter quantity
     * @param limit Smallest acceptable integer allowed
     * @return valid input from the user
     */
    private static int getUserInt(Scanner sc, String text, int limit) {
        int n;
        while (true) {
            System.out.print(text);
            try {
                n = Integer.parseInt(sc.nextLine());
                if (n >= limit) {
                    return n;
                }
            } catch (NumberFormatException e) {}
        }
    }
}