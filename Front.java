import java.io.FileNotFoundException;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Frontend implements FrontendInterface {
    BackendPlaceholderFrontend backEnd;
    Boolean exit = false;
    Scanner scanner;

    public Frontend(Backend back) {
        this.backEnd = back;
        this.scanner = new Scanner(System.in);
    }
    /**
     * this lists all the options for commands that you can use and gives feedback about
     * what the user should enter if it receives an invalid input
     */
    @Override
    public void mainMenu() {

        int choice = 0;

        while (!exit) {
            printChoices();
            choice = getInput();
            switch (choice) {
                case 1:
                    loadFile();
                    break;
                case 2:
                    searchLowestMiles();
                    break;
                case 3:
                    int choice2 = getSearchGreaterThanOrEqualToInput();
                    searchGreaterThanOrEqualTo(choice2);
                    break;
                case 4:
                    exit();
                    break;

                default:
                    System.out.println("Use a valid input");
                    break;
            }

        }


    }
    private void printChoices() {
        System.out.println(
                "1. Load File\n" + "2. Search for the car with lowest miles\n"
                        + "3. Search for cars with more than a specified amount of miles\n" + "4. Exit program");
    }
    /**
     * gets input for the main menu
     * @return returns the input
     */
    private int getInput() {

        int choice = 0;
        while (choice < 1 || choice > 4) {
            try {
                System.out.println("\nChoose a command:");

                choice = Integer.parseInt(scanner.nextLine());

            } catch (NumberFormatException e) {
                System.out.println("\nInvalid selection");
                printChoices();
            }
        }
        return choice;
    }

    /**
     * gets input for the searchGreaterThanOrEqualTo method
     * @return the input
     */
    private int getSearchGreaterThanOrEqualToInput() {

        int choice = 0;
        while (choice < 1) {
            try {
                System.out.println("\nChoose an amount of miles to search for greater than or equal to:");
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid selection");
            }
        }
        return choice;
    }
    /**
     * Loads the data file of cars that will be used
     */
    @Override
    public void loadFile() {
        try {
            backEnd.ReadCsv("cars.csv");
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
        System.out.println("file loaded");
    }
    /**
     * Searches the data file and lists the cars with the lowest mileage
     * @return a String of the cars found
     */
    @Override
    public void searchLowestMiles() {
        System.out.println(backEnd.ListMinimumMilage());
    }

    /**
     * Tests the searchGreaterThanOrEqualTo method to see if it functions correctly
     */
    @Override
    public void searchGreaterThanOrEqualTo(int miles) {

        System.out.println(backEnd.ListAboveThreshold(miles));
    }
    /**
     * Tests the exit method to see if it functions correctly
     */
    @Override
    public void exit() {
        exit = true;
        System.out.println("Exited program");

    }
>>>>>>> origin/frontend
}