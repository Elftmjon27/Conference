/**
 * The Table class creates an object that is representative of a table at the conference.
 * It stores its assigned number, total seats, total seats available, which attendees are sitting there, total number of people at the table
 * 
 * @author Jonathan Elftman
 * @since 11/24/2026
 */
public class Table {
    private int tableNum; // Number assigned to table
    private int totalSeats; // number of seats
    private Attendee[] people; // array of references to attendees
    private int totalPeople = 0; // number of people at table starting from 0
    private String[] companies; // array that converts company number to company name

    /**
     * Creates a table object
     * 
     * @param num  numbering given to the table
     * @param seats  amount of seats at the table
     * @param companies  array of Strings that allows the table to easily convert from company number to company name
     * @throws NegativeArraySizeException if seats {@code < 0}
     */
    public Table(int num, int seats, String[] companies) {
        tableNum = num;
        totalSeats = seats;
        people = new Attendee[seats];
        this.companies = companies;
    }
    
    // returns whether there is a seat available at table
    /**
     * Returns whether the table has an avaiable seat
     * 
     * @return whether total people at the table is less than total seats at the table
     */
    public boolean seatAvail() {
       return totalPeople < totalSeats - 1;
    }

    // adds someone to the table
    /**
     * Adds an attendee object to the table such that they are "sitting" at the table
     * 
     * @param a Attendee object to add to the table
     */
    public void addPerson(Attendee a) {
        people[totalPeople] = a;
        totalPeople++;
    }

    // returns the amount of people from company c at the table
    /**
     * Returns the amount of attendees from the same company
     * 
     * @param c number for the company we are interested in
     * @return amount of people from the same company numbered c
     */
    public int amountFromCompany(int c) {
        int output = 0;
        for (int i = 0; i < totalPeople; i++) {
            if (people[i].getCompanyNum() == c) {
                output++;
            }
        }
        return output;
    }

    // returns a string of people from a specific company at the table
    /**
     * Creates a string of people from the same company at the table
     * 
     * @param name name of company we are interested in
     * @return String listing people's full name with table number (ex: John Johnson - Table 1), separated people with {@code \n}
     */
    public String peopleFromCompany(String name) {
        String output = "";
        for (int i = 0; i < totalPeople; i++) {
            if (companies[people[i].getCompanyNum() - 1].equals(name)) {
                output += people[i].getFullName() + " - Table " + tableNum + "\n";
            }
        }
        return output;
    }

    // returns whether the table has someone called name
    /**
     * Checks for a specific person at the table
     * 
     * @param name name of individual code is looking for
     * @return {@code true} if someone with the given full name is sitting at the table, else returns {@code false}
     */
    public boolean hasPerson(String name) {
        for (int i = 0; i < totalPeople; i++) {
            if (people[i].getFullName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    // returns who is sitting at the table
    /**
     * Cretes a string version of the table with all attendees sitting at the table
     * 
     * @return Table's numbering and attendees at the table with their respective companies, entries separated by {@code \n}
     */
    public String allPeople() {
        String names = "Table " + tableNum + ":\n";
        for (int i = 0; i < totalPeople; i++) {
            names += people[i].getFullName() + " - " + companies[people[i].getCompanyNum() - 1] + "\n";
        }
        return names;
    }
}