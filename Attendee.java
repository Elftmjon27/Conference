// Class that defines attendee objects, based on names.csv format
/**
 * The Attendee class creates an object that is meant to be representative of an attendee to the conference.
 * It is intended to take a line from the names.csv file directly (Format: "Rank,Last_Name,First_Name,CompanyNumber")
 * 
 * @author Jonathan Elftman
 * @since 12/1/2026
 */
public class Attendee {
    private int rank;
    private String lastName;
    private String firstName;
    private int companyNum;
    private int tableNum; // numbered table attendee is at

    // line is intended to be a line from names.csv, assumes line isn't null
    /**
     * Creates an Attendee object
     * 
     * @param line Line from names.csv (Format: "Rank,Last_Name,First_Name,CompanyNumber")
     * @throws IllegalArgumentException if line from names.csv is not in intended format
     * @throws NumberFormatException if first and last entries in line are not integers in a String
     */
    public Attendee(String line) {
        String[] words = line.split(",");
        rank = Integer.parseInt(words[0]);
        lastName = words[1];
        firstName = words[2];
        companyNum = Integer.parseInt(words[3]);
        //System.out.println("Added " + firstName + " " + lastName);
    }

    /**
     * Getter method for attendee's rank
     * 
     * @return rank, ranks who registers starting from 1 and increases
     */
    public int getRank() {
        return rank;
    }

    /**
     * Getter method for attendee's full name
     * 
     * @return attendee's full name, combines firstName and lastName
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Getter method for attendee's company number
     * 
     * @return attendee's company number
     */
    public int getCompanyNum() {
        return companyNum;
    }

    /**
     * Setter method for attendee's table number
     * 
     * @param n Table number
     */
    public void setTableNum(int n) {
        tableNum = n;
    }

    /**
     * Getter method for attendee's table number
     * 
     * @return attendee's table number
     */
    public int getTableNum() {
        return tableNum;
    }
}