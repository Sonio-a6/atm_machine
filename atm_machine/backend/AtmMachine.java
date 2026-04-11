import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class AtmMachine {
    private double balance;
    private final String pin;
    private final List<String> transactionHistory;
    private static final String DATA_FILE = "atm_data.txt";

    public AtmMachine(double initialBalance, String initialPin) {
        this.pin = initialPin;
        this.transactionHistory = new ArrayList<>();
        
        if (!loadState()) {
            this.balance = initialBalance;
            this.transactionHistory.add("Account Initialized. Balance: Rs: " + String.format("%.2f", initialBalance));
            saveState();
        }
    }

    private boolean loadState() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return false;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String balanceLine = reader.readLine();
            if (balanceLine != null) {
                this.balance = Double.parseDouble(balanceLine);
            }
            this.transactionHistory.clear();
            String historyLine;
            while ((historyLine = reader.readLine()) != null) {
                this.transactionHistory.add(historyLine);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void saveState() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            writer.println(this.balance);
            for (String record : transactionHistory) {
                writer.println(record);
            }
        } catch (IOException e) {
            System.err.println("Error saving state.");
        }
    }

    public boolean login(Scanner scanner) {
        int attempts = 3;
        System.out.println("Welcome to the Virtual ATM!");

        while (attempts > 0) {
            System.out.print("Please enter your PIN: ");
            String enteredPin = scanner.next();

            if (this.pin.equals(enteredPin)) {
                System.out.println("Login successful!");
                return true;
            } else {
                attempts--;
                System.out.println("Incorrect PIN. Attempts remaining: " + attempts);
            }
        }

        System.out.println("Too many incorrect attempts. Account locked.");
        return false;
    }

    public void displayMenu() {
        System.out.println("\n=== ATM Machine Console ===");
        System.out.println("1. Check Balance");
        System.out.println("2. Deposit Money");
        System.out.println("3. Withdraw Money");
        System.out.println("4. View Mini-Statement");
        System.out.println("5. Exit");
        System.out.print("Please choose an option: ");
    }

    public void checkBalance() {
        System.out.printf("Your current balance is: Rs: %.2f%n", balance);
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            String receipt = String.format("Deposited: Rs: %.2f | New balance: Rs: %.2f", amount, balance);
            transactionHistory.add(receipt);
            System.out.println("Successfully " + receipt);
            saveState();
        } else {
            System.out.println("Invalid deposit amount.");
        }
    }

    public void withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            String receipt = String.format("Withdrew:  Rs: %.2f | Remaining balance: Rs: %.2f", amount, balance);
            transactionHistory.add(receipt);
            System.out.println("Successfully " + receipt);
            saveState();
        } else if (amount > balance) {
            System.out.println("Insufficient funds.");
        } else {
            System.out.println("Invalid withdrawal amount.");
        }
    }

    public void printMiniStatement() {
        System.out.println("\n--- Mini-Statement ---");
        for (String record : transactionHistory) {
            System.out.println(record);
        }
        System.out.println("----------------------");
    }

    public void pauseAndClearScreen(Scanner scanner) {
        System.out.println("\nPress '0' and ENTER to continue...");
        scanner.next(); 
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        // Initialize with 1M balance and a default PIN of "1234"
        AtmMachine atm = new AtmMachine(1000000.00, "1234");

        if (!atm.login(scanner)) {
            scanner.close();
            return;
        }

        atm.pauseAndClearScreen(scanner);
        boolean isRunning = true;

        while (isRunning) {
            atm.displayMenu();

            if (scanner.hasNextInt()) {
                int choice = scanner.nextInt();

                switch (choice) {
                    case 1:
                        atm.checkBalance();
                        atm.pauseAndClearScreen(scanner);
                        break;
                    case 2:
                        System.out.print("Enter amount to deposit: Rs: ");
                        if (scanner.hasNextDouble()) {
                            double depositAmount = scanner.nextDouble();
                            atm.deposit(depositAmount);
                        } else {
                            System.out.println("Invalid input. Please enter a valid numeric amount.");
                            scanner.next(); // clear the invalid input
                        }
                        atm.pauseAndClearScreen(scanner);
                        break;
                    case 3:
                        System.out.print("Enter amount to withdraw: Rs: ");
                        if (scanner.hasNextDouble()) {
                            double withdrawAmount = scanner.nextDouble();
                            atm.withdraw(withdrawAmount);
                        } else {
                            System.out.println("Invalid input. Please enter a valid numeric amount.");
                            scanner.next(); // clear the invalid input
                        }
                        atm.pauseAndClearScreen(scanner);
                        break;
                    case 4:
                        atm.printMiniStatement();
                        atm.pauseAndClearScreen(scanner);
                        break;
                    case 5:
                        System.out.println("Thank you for using the ATM. Goodbye!");
                        isRunning = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please select an option from 1 to 5.");
                        atm.pauseAndClearScreen(scanner);
                }
            } else {
                System.out.println("Invalid input. Please enter a number from 1 to 5.");
                scanner.next(); // clear the invalid input
                atm.pauseAndClearScreen(scanner);
            }
        }

        scanner.close();
    }
}
