import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

/**
 * Console entry point for the Fixed Deposit Management application.
 *
 * <p>Presents a simple text menu that lets a user:</p>
 * <ol>
 *   <li>Create a new fixed deposit</li>
 *   <li>View all deposits created so far</li>
 *   <li>View a summary (totals across all deposits)</li>
 *   <li>Exit</li>
 * </ol>
 */
public class FixedDepositApp {

    private final Scanner scanner = new Scanner(System.in);
    private final FixedDepositService depositService = new FixedDepositService();

    public static void main(String[] args) {
        new FixedDepositApp().run();
    }

    /** Runs the main menu loop until the user chooses to exit. */
    public void run() {
        System.out.println("=========================================");
        System.out.println(" Welcome to the Fixed Deposit Management System");
        System.out.println("=========================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readMenuChoice();

            switch (choice) {
                case 1 -> createDeposit();
                case 2 -> viewAllDeposits();
                case 3 -> viewSummary();
                case 4 -> {
                    System.out.println("Thank you for using the Fixed Deposit System. Goodbye!");
                    running = false;
                }
                default -> System.out.println("Invalid choice. Please select a number between 1 and 4.");
            }
        }
        scanner.close();
    }

    private void printMenu() {
        System.out.println("\n----------------- MENU -----------------");
        System.out.println("1. Create a new Fixed Deposit");
        System.out.println("2. View all Fixed Deposits");
        System.out.println("3. View summary");
        System.out.println("4. Exit");
        System.out.print("Enter your choice: ");
    }

    private int readMenuChoice() {
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());
            return choice;
        } catch (NumberFormatException e) {
            return -1; // triggers "invalid choice" message in the caller
        }
    }

    // ---------------------------------------------------------------
    // Create deposit flow
    // ---------------------------------------------------------------

    private void createDeposit() {
        System.out.println("\n--- Create New Fixed Deposit ---");

        String name = readAccountHolderName();
        BigDecimal principal = readPrincipal();
        BigDecimal rate = readInterestRate();
        int years = readDuration();

        try {
            FixedDeposit deposit = depositService.createDeposit(name, principal, rate, years);
            System.out.println("\nDeposit created successfully!");
            printDepositDetails(deposit);
        } catch (InvalidDepositException e) {
            System.out.println("\nCould not create deposit: " + e.getMessage());
        }
    }

    private String readAccountHolderName() {
        System.out.print("Enter account holder name: ");
        return scanner.nextLine().trim();
    }

    /** Repeatedly prompts until a syntactically valid decimal number is entered. */
    private BigDecimal readPrincipal() {
        while (true) {
            System.out.print("Enter principal amount (e.g. 50000): ");
            String input = scanner.nextLine().trim();
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format. Please enter a numeric amount.");
            }
        }
    }

    private BigDecimal readInterestRate() {
        while (true) {
            System.out.print("Enter annual interest rate in % (e.g. 6.5): ");
            String input = scanner.nextLine().trim();
            try {
                return new BigDecimal(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format. Please enter a numeric rate.");
            }
        }
    }

    private int readDuration() {
        while (true) {
            System.out.print("Enter duration in whole years (e.g. 5): ");
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number format. Please enter a whole number of years.");
            }
        }
    }

    private void printDepositDetails(FixedDeposit deposit) {
        System.out.println("-----------------------------------------");
        System.out.println("Deposit ID        : " + deposit.getDepositId());
        System.out.println("Account Holder    : " + deposit.getAccountHolderName());
        System.out.printf ("Principal Amount  : %,.2f%n", deposit.getPrincipal());
        System.out.printf ("Interest Rate     : %.2f%%%n", deposit.getAnnualInterestRate());
        System.out.println("Duration          : " + deposit.getDurationInYears() + " year(s)");
        System.out.println("Deposit Date      : " + deposit.getDepositDate());
        System.out.println("Maturity Date     : " + deposit.getMaturityDate());
        System.out.printf ("Interest Earned   : %,.2f%n", deposit.getInterestEarned());
        System.out.printf ("Maturity Amount   : %,.2f%n", deposit.getMaturityAmount());
        System.out.println("-----------------------------------------");
    }

    // ---------------------------------------------------------------
    // View flows
    // ---------------------------------------------------------------

    private void viewAllDeposits() {
        System.out.println("\n--- All Fixed Deposits ---");
        if (!depositService.hasDeposits()) {
            System.out.println("No deposits have been created yet.");
            return;
        }
        List<FixedDeposit> deposits = depositService.getAllDeposits();
        for (FixedDeposit deposit : deposits) {
            System.out.println(deposit);
        }
        System.out.println("Total deposits: " + deposits.size());
    }

    private void viewSummary() {
        System.out.println("\n--- Summary ---");
        if (!depositService.hasDeposits()) {
            System.out.println("No deposits have been created yet.");
            return;
        }
        System.out.printf("Total Principal Invested : %,.2f%n", depositService.getTotalPrincipalInvested());
        System.out.printf("Total Maturity Value     : %,.2f%n", depositService.getTotalMaturityValue());
        System.out.println("Number of Deposits       : " + depositService.getAllDeposits().size());
    }
}
