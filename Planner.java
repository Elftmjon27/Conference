// Class that creates the plan and arrangement of tables
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
/**
 * Central program that creates a table arrangement for conference; additionally, allows user to add additionally people before generating table arrangement.
 * 
 * @author Jonathan
 * @since 11/24/2026
 */
public class Planner {
    private int totalTables; // number of tables
    private Table[] tableList; // references to all tables
    
    private int totalSeatsPerTable; // number of seats per table
    private int companyLimit; // maximum amount of peolpe from the same company allowed at a table
    private int totalSeats;

    private Attendee[] allPeople; // references to everyone attending
    private int totalPeople = 0; // number of people attending starting from 0

    private String[] allCompanies; // names of companies
    private int[] companyFrequency; // counts the number of people from a company attending
    private int totalCompanies = 0; // number of companies that have number attending

    private String[] order; // Ordered by company with most employees attending to least, records indexes of employees, used in algorithm

    /**
     * Creates table objects using {@link Table} and records all registered guests
     * 
     * @param tableAmount Number of tables at the conference
     * @param seatsPerTableAmount Number of seats at each table at the conference
     * @param limit Limit of how many people from the same company allowed at each table
     * @throws NegativeArraySizeException if {@code tableAmount < 0 || seatsPerTableAmount < 0}
     */
    public Planner(int tableAmount, int seatsPerTableAmount, int limit)  {
        totalTables = tableAmount;
        totalSeatsPerTable = seatsPerTableAmount;
        companyLimit = limit;
        totalSeats = tableAmount * seatsPerTableAmount;
        allPeople = new Attendee[totalSeats]; // one person to one seat
        allCompanies = new String[totalSeats]; // if every company sends one person, then # of companies = # of seats
        tableList= new Table[totalTables]; // total number of table need that amount of tables
        companyFrequency = new int[totalSeats]; // same size as allCompanies list
        order = new String[totalSeats]; // same size as companyFrequency

        // creates 0 entries for company frequency list
        for (int j = 0; j < totalSeats; j++) {
            companyFrequency[j] = 0;
            order[j] = "";
        }

        // creates list of people attending who have already registered
        int temp = createPeopleList();
        if (temp == 0) {
            System.out.println("Can't find list of people, unable to make table arrangement");
            return;
        } else if (temp == 1) {
            System.out.println("Too many people, unable to make table arrangement");
            return;
        }

        // creates list of companies
        if (!createCompaniesList()) {
            System.out.println("Can't find list of companies, unable to make table arrangement");
            return;
        }

        // creates table objects
        for (int i = 0; i < totalTables; i++) {
            tableList[i] = new Table((i + 1), totalSeatsPerTable, allCompanies);
        }
        
        navigation1(new Scanner(System.in));
    }

    // fills out allPeople array with all attendees in names.csv
    // returns 0 if can't find file, 1 if too many people, and 2 if successfully created list
    /**
     * Records all registered attendees in names.csv
     * 
     * @return integer corresponding to one of the following results:
     * <ul>
     * <li> {@code 0} if program can't find names.csv file
     * <li> {@code 1} if there are not enough seats for everyone that has registered
     * <li> {@code 2} if everything is successful
     * <ul>
     */
    private int createPeopleList() {
        File list = new File("names.csv");
        try {
            Scanner scanName = new Scanner(list);
            Attendee a;

            while(scanName.hasNext()) {
                totalPeople++;
                if (totalPeople == totalSeats) {
                    return 1;
                }
                a = new Attendee(scanName.nextLine());
                allPeople[totalPeople - 1] = a;
                companyFrequency[a.getCompanyNum() - 1]++;
                order[a.getCompanyNum() - 1] += (a.getRank() - 1) + ",";
            }
            scanName.close();
            return 2;
        } catch (FileNotFoundException e) {
            return 0;
        }
    }

    // fills out allCompanies array with all companies with people attending, companies in companies.csv
    // returns true if found companies.csv and successfully created list, false if couldn't find it
    /**
     * Records all companies that have registered employees attending in companies.csv. Companies that have {@code 0} employees attending shouldn't be included.
     * 
     * @return {@code true} if program found companies.csv file, and {@code false} if it couldn't find the file
     */
    private boolean createCompaniesList() {
        File list = new File("companies.csv");
        try {
            Scanner scanComp = new Scanner(list);
            
            String[] text;
            while(scanComp.hasNext()) {
                text = scanComp.nextLine().split(",");
                allCompanies[totalCompanies] = text[1];
                totalCompanies++;
            }
            return true;
        } catch (FileNotFoundException e) {
            return false;
        }
    }

    // method that gets what user want to do in the beginning (before making table arrangement)
    /**
     * Recursive method used to see what the user wants to do and guides them to correct method before generating table arrangement.
     * Here, users can either add someone to the guest list or try to generate the table arrangement
     * 
     * @param sc Scanner object used as parameter for {@link getUserInput1(Scanner)}
     */
    private void navigation1(Scanner sc) {
        /*
        for (int i = 0; i < totalCompanies; i++) {
            System.out.println(allCompanies[i] + " - " + companyFrequency[i] + " employees attending");
        }
        */
        if (!getUserInput1(sc)) {
            addPerson(sc);
        } else {
            if (!generateTableArrangement()) {
                System.out.println("Unable to generate table arrangement");
                return;
            }
            navigation2(sc);
        }
        navigation1(sc);
    }

    // returns the user input with boolean (true if want to add name and false if want to see table arrangement), used in navigation1()
    /**
     * Gets what the user wants to do in the beginning stages, so user can either add person or generate table arrangement. If the user enters text that doesn't include "table,"
     * "arrangement," or "add," then the method will loop back to itself.
     * 
     * @param sc Scanner object used to see what the user entered
     * @return {@code true} if the user wants to generate the table arrangement, and {@code false} if user wants to add a person
     */
    private boolean getUserInput1(Scanner sc) {
        System.out.println("\nDo you want to see the table arrangement or add an attendee?");
        String input = sc.nextLine().toLowerCase();

        if (input.contains("table") || input.contains("arrangement")) {
            return true;
        } else if (input.contains("add")) {
            return false;
        } else {
            return getUserInput1(sc);
        }
    }

    // method that gets what user want to do after making the table arrangement
    /**
     * Recursive method used to see what the user wants to do and guides them to the correct method after generating the table arrangement, given that a valid table arrangement is possible.
     * 
     * @param sc Scanner object used as parameter for {@link getUserInput2(Scanner)}
     */
    private void navigation2(Scanner sc) {
        int n = getUserInput2(sc);

        if (n == 0) {
            System.out.println(); // aesthetics
            for (int i = 0; i < totalTables; i++) {
                System.out.println(tableList[i].allPeople());
            }
        } else if (n == 1) {
            int a = getUserInt(sc);
            System.out.println(); // aesthetics
            System.out.print(tableList[a].allPeople());
        } else if (n == 2) {
            System.out.print("Enter full name: ");
            String name = sc.nextLine();
            boolean found = false;
            
            for (int j = 0 ; j < totalTables && !found; j++) {
                if (tableList[j].hasPerson(name)) {
                    System.out.println(name + " is at table " + (j + 1));
                    found = true;
                }
            }

            if (!found) {
                System.out.println("Unable to find the table where " + name);
            }
        } else if (n == 3) {
            System.out.print("\nCompany name: ");
            String c = sc.nextLine();
            String names = "\n"; // aesthetics
            for (int k = 0; k < totalTables; k++) {
                names += tableList[k].peopleFromCompany(c);
            }
            System.out.println(names.substring(0, names.length() - 1)); // substring b/c not want extra \n char from method
        }

        navigation2(sc);
    }

    /**
     * Gets what the user wants to do in the late stages. The user can do the following: Print the table arrangement, see all guests at an individual table, find where a guest is sitting, or find where employees from a specific company are sitting.
     * If the user enters text that doesn't including "print," "see," "guests," "individual table," "find," "guest," "generate," or "company," then the method will loop back to itself.
     * 
     * @param sc Scanner object used to see what the user entered
     * @return integer corresponding to one of the following results:
     * <ul>
     * <li> {@code 0} if user wants the table arrangement printed
     * <li> {@code 1} if user wants to see all guests at an individual table
     * <li> {@code 2} if user wants to find where someone is sitting
     * <li> {@code 3} if user wants to see where employees from the same company are sitting
     * <ul>
     */
    private int getUserInput2(Scanner sc) {
        System.out.println("\nDo you want to print the table arrangement, see all guests at an indiviudal table, find where a guest is sitting, or generate where people from a company are sitting");
        String input = sc.nextLine().toLowerCase();

        if (input.contains("print")) {
            return 0;
        } else if (input.contains("see") || input.contains("guests") || input.contains("individual table")) {
            return 1;
        } else if (input.contains("find") || input.contains("guest")) {
            return 2;
        } else if (input.contains("generate") || input.contains("company")) {
            return 3;
        }
        return getUserInput2(sc);
    }

    // returns the int user enters for table number, used in navigation2()
    /**
     * Gets integer between 1 and the total amount of tables inclusively from the user. Loops inside the method until user gives valid answer.
     * 
     * @param sc Scanner object to get user input
     * @return valid integer from user
     */
    private int getUserInt(Scanner sc) {
        String input;
        int n;
        do {
            System.out.print("Enter the table you want to see: ");
            input = sc.nextLine();
            try {
                n = Integer.parseInt(input);
                if (n >= 1 && n <= totalTables) {
                    return n - 1;
                }
            } catch (NumberFormatException e) {}
        } while (true);
    }

    // Asks user for information about person and then adds them to list
    /**
     * Prompts user for information for someone they want to add to guest list. 
     * If no seats available, returns {@code null} and prints out "All seats full, unable to register anyone else."
     * If user enters someone who has already registered, returns {@code null} and prints out that the person is already on the guest list
     * 
     * @param sc Scanner object used to get user inputs about guest infomation
     */
    private void addPerson(Scanner sc) {
        if (totalPeople == totalSeats) {
            System.out.println("All seats full, unable to register anyone else");
            return;
        }

        System.out.print("\nFirst Name: ");
        String firstName = sc.nextLine();
        
        System.out.print("Last Name: ");
        String lastName = sc.nextLine();

        System.out.print("Company: ");
        String company = sc.nextLine();

        if (confirmAddPerson(sc, firstName + " " + lastName, company)) {
            if (!newPersonCheck(firstName, lastName, company)) {
                System.out.println(firstName + " " + lastName + " is already on the guest list");
            }
        }
        return;
    }

    // returns whether user has confirmed that want to add person with name name and from company company
    /**
     * Prompts user to confirm that they want to add person to guest list. Accepts only "y" or "n," loops until user enters either one
     * 
     * @param sc Scanner object used to get user input
     * @param name Name of individual user wants to add
     * @param company Company that user-entered individual wants to add works for
     * @return {@code true} if user enters "y" and {@code false} if user enters "n"
     */
    private boolean confirmAddPerson(Scanner sc, String name, String company) {
        String input;
        while (true) {
            System.out.println("\nConfirm you want to add the following person:");
            System.out.println("Name: " + name + "\nCompany: " + company);
            System.out.print("Enter y or n: ");
            input = sc.nextLine();

            if (input.equals("y")) {
                return true;
            } else if (input.equals("n")) {
                return false;
            }
        }
    }

    // returns whether someone is already attending, adds them to attending list if not already attending
    /**
     * Checks whether user-entered guest is already registered. If not already registered, adds new person to records, along with company if first employee from company not on companies.csv.
     * 
     * @param firstName First name of the individual the user wants to add
     * @param lastName Last name of the individual the user wants to add
     * @param company Name of company associated with individual the user wants to add
     * @return {@code false} if individual is already registered, and {@code true} if individual is new
     */
    private boolean newPersonCheck(String firstName, String lastName, String company) {
        for (int i = 0; i < totalPeople; i++) { // checks if person is already in the system
            if (allPeople[i].getFullName().equals(firstName + " " + lastName) && allCompanies[allPeople[i].getCompanyNum() - 1].equals(company)) {
                return false;
            }
        }

        // gets the company number, person not already in system
        int companyNum = 0; // 0 is placeholder to avoid compiler complaints
        for (int i = 0; i < totalCompanies; i++) {
            if (allCompanies[i].equals(company)) {
                companyFrequency[i]++;
                companyNum = i + 1;
            }
        }
        if (companyNum == 0) { // if company not already in system
            //System.out.println("New Company");
            companyNum = totalCompanies + 1;
            //System.out.println("total Companies = " + (totalCompanies + 1));
            // adding company to records
            allCompanies[totalCompanies] = company;
            companyFrequency[totalCompanies] = 1;
            totalCompanies++;
        }

        allPeople[totalPeople] = new Attendee("" + (totalPeople + 1) + "," + lastName + "," + firstName + "," + companyNum);
        order[companyNum - 1] += totalPeople + ","; 
        //System.out.println("totalPeople" + totalPeople);
        //System.out.println("order[" + (companyNum - 1) + "] = " + order[companyNum - 1]);
        totalPeople++;
        return true;
    }

    // returns whether a proper table arrangment can be created, if one can exist, then it make it
    /**
     * method that does final checks that table arrangement generator is possible and calls table generating algorithm.
     * 
     * @return {@code false} if proper table arrangement is impossible, and returns {@code true} if possible table arrangement is possible.
     */
    private boolean generateTableArrangement() {
        // Checking that every company isn't sending to many people such that it would prevent the limit of x people from same company per table
        int maxCompanyAttendees = companyLimit * totalTables;
        for (int j = 0; j < totalCompanies; j++) {
            if (companyFrequency[j] > maxCompanyAttendees) {
                return false;
            }
        }

        if (totalCompanies < Math.ceil((double) ((totalPeople) / (totalTables * companyLimit))) || totalCompanies > totalTables* totalSeatsPerTable) {
            return false;
        }
        // System.out.println("all companies satisfy the limit\n");
        return spreadAlgorithm();
        //return greedyAlgorithm() || spreadAlgorithm() || correctionAlgorithm() || isolationAlgorithm();
    }

    /* Algorithm for creating a table arrangement
    Starts with first table, puts people there until either table full or too many people from same company at table is met, then moves to next table
    If table full, it ignores it and does the same approach to the next table
    Returns true if algorithm successful, and false if it fails
    */
   /**
    * Algorithm that creates table arrangement by going through the list of attendees and assigning them to the table with the lowest number 
    * or the next available spot that satisfies the limit of x number of people from the same company at a table. It is called greedyAlgorithm b/c algorithm is being greedy
    * and assigning people to single table repeatedly, ignoring future consequences and limitations.
    * 
    * @deprecated Greedy Algorithm works in some innstances and others not. By assigning attendees to lowest table number,
    *  if a group of employees from the same company registered late, then not enough tables will be available for them.
    * Greedy Algorithm replaced by {@link spreadAlgorithm()}.
    * @return {@code true} if able to generate table arrangement, {@code false} if unsuccessful
    */
    private boolean greedyAlgorithm() {
        System.out.println("Greedy Algorithm -----------------------");
        int firstFreeTableIndex = 0; // index of the first table that has available seats
        int varyIndex;
        int companyNum;
        Table t;
        Attendee a;
        for (int i = 0; i < totalPeople; i++) {
            a = allPeople[i];
            System.out.println("Current Attendee = "  + a.getFullName());
            companyNum = a.getCompanyNum();
            System.out.println("Company Number of person = " + a.getCompanyNum());
            varyIndex = firstFreeTableIndex;
            System.out.println("varyIndex = " + varyIndex);
            t = tableList[varyIndex];
            System.out.println("Table " + (varyIndex + 1));
            System.out.println("People at the table of varyIndex = " + t.allPeople());
            System.out.println("Total tables = " + totalTables);
            
            // finds table that hasn't reached the limit of x people from same company at a table
            while(t.amountFromCompany(companyNum) == companyLimit) {
                varyIndex++;
                if (varyIndex == totalTables) { // only equals totalTables if has checked last table
                    System.out.println("\nNo more tables left b/c varyIndex = " + varyIndex);
                    return false;
                } else {
                    t = tableList[varyIndex];
                    System.out.println("Table " + (varyIndex + 1));
                    System.out.println("People at the table of varyIndex = " + t.allPeople());
                    System.out.println("Total tables = " + totalTables);
                }
            }

            t.addPerson(a); // adds person a to the table
            System.out.println();

            if (!t.seatAvail()) {
                firstFreeTableIndex++; // updates variable is table has become full
                if (firstFreeTableIndex == totalTables) { // if out of tables, checks whether put everyone at a table
                    if (i == totalPeople - 1) {
                        return true;
                    } else {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /* Algorithm for creating table arrangement
    Assigns seats at table one by one (ex: at some instance, every table will have one person)
    If assigning a seat will break the limit of the amount of the same people at the company, put that person at the next available table
    Returns true if algorithm successful, and false if it fails 
    */
   /**
    * Algorithm that creates table arrangement by spreading employees from the same company across all tables, ensuring the maximum amount of people satisfying the limit of
    * people from the same company.
    * 
    * @return (@code true) if able to generate table arrangement, {@code false} if unsuccessful
    */
    private boolean spreadAlgorithm() {
        //System.out.println("\n\nSpread Algorithm -----------------------------------\n\n");
        int firstFreeTableIndex = 0; // base index
        int varyIndex;
        int length = totalCompanies;
        //System.out.println("Length = " + length + "\n\n");
        int length2;
        String[] line;
        for (int i = 0; i < length; i++) {
            line = order[i].split(",");
            length2 = line.length;
            
            //System.out.println("Length2 = " + length2 + "-----------------------------------");
            //System.out.println("Iteration = " + (i + 1));
            
            for (int j = 0; j < length2; j++) {
                varyIndex = firstFreeTableIndex;
                //System.out.println("Line[" + j + "] = " + line[j]);
                //System.out.println("varyIndex = " + varyIndex + "\n");
                tableList[varyIndex].addPerson(allPeople[Integer.parseInt(line[j])]);
                firstFreeTableIndex = (firstFreeTableIndex + 1) % (totalTables);
            }
        }
        return true;
    }

    /* Algorithm for creating table arrangement
    Populates every table with people without checking for limit of amount of people at the same company at the same table
    Once everyone assigned, looks at each table and swaps people such that the limit is satisfied
    Returns true if algorithm successful, and false if it fails
    */
   /* Unused, so commented
   private boolean correctionAlgorithm() {

        return true;
   }
   */

    /* Algortithm for creating table arrangement
    Ranks each company by how many of its people are attending
    Populates each table starting with company with most people attending while fulfilling the limit of x people from same company per table
    */
    /* Unused, so commented
    private boolean isolationAlgorithm() {

        return true;
    }
    */
}
