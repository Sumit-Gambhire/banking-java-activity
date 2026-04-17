package banking.ui;

import banking.exceptions.BankingException;
import banking.models.Account;
import banking.models.Transaction;
import banking.models.SavingsAccount;
import banking.services.BankSystem;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static BankSystem bankSystem;
    private static Scanner scanner;

    public static void main(String[] args) {
        bankSystem = BankSystem.load();
        scanner = new Scanner(System.in);

        boolean running = true;
        while (running) {
            System.out.println("\n=== Welcome to the Java Banking System ===");
            if (bankSystem.getLoggedInUser() == null) {
                running = displayGuestMenu();
            } else {
                running = displayUserMenu();
            }
        }
        System.out.println("Thank you for using the Java Banking System. Goodbye!");
        scanner.close();
    }

    private static boolean displayGuestMenu() {
        System.out.println("1. Register");
        System.out.println("2. Login");
        System.out.println("3. Exit");
        System.out.print("Choose an option: ");
        
        String choice = scanner.nextLine();
        switch (choice) {
            case "1":
                handleRegister();
                return true;
            case "2":
                handleLogin();
                return true;
            case "3":
                return false;
            default:
                System.out.println("Invalid option. Please try again.");
                return true;
        }
    }

    private static boolean displayUserMenu() {
        System.out.println("\n=== User Dashboard (" + bankSystem.getLoggedInUser().getUsername() + ") ===");
        System.out.println("1. Create New Account");
        System.out.println("2. View My Accounts");
        System.out.println("3. Deposit Money");
        System.out.println("4. Withdraw Money");
        System.out.println("5. Transfer Funds");
        System.out.println("6. View Transaction History");
        System.out.println("7. Apply Savings Interest");
        System.out.println("8. Close Account");
        System.out.println("9. Logout");
        System.out.print("Choose an option: ");

        String choice = scanner.nextLine();
        try {
            switch (choice) {
                case "1":
                    handleCreateAccount();
                    break;
                case "2":
                    handleViewAccounts();
                    break;
                case "3":
                    handleDeposit();
                    break;
                case "4":
                    handleWithdraw();
                    break;
                case "5":
                    handleTransfer();
                    break;
                case "6":
                    handleViewHistory();
                    break;
                case "7":
                    handleApplyInterest();
                    break;
                case "8":
                    handleCloseAccount();
                    break;
                case "9":
                    bankSystem.logout();
                    System.out.println("Logged out successfully.");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        } catch (BankingException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number format.");
        } catch (Exception e) {
            System.out.println("An unexpected error occurred: " + e.getMessage());
        }
        return true;
    }

    private static void handleRegister() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        
        try {
            bankSystem.registerUser(username, password);
            System.out.println("Registration successful. You can now login.");
        } catch (BankingException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    private static void handleLogin() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        if (bankSystem.login(username, password)) {
            System.out.println("Login successful.");
        } else {
            System.out.println("Invalid username or password.");
        }
    }

    private static void handleCreateAccount() throws BankingException {
        System.out.print("Account Type (savings/current): ");
        String type = scanner.nextLine();
        System.out.print("Account Holder Name: ");
        String name = scanner.nextLine();
        System.out.print("Set 4-digit PIN: ");
        String pin = scanner.nextLine();

        bankSystem.createAccount(type, name, pin);
    }

    private static void handleViewAccounts() {
        List<Account> accounts = bankSystem.getMyAccounts();
        if (accounts.isEmpty()) {
            System.out.println("You don't have any active accounts.");
            return;
        }
        System.out.println("--- Your Accounts ---");
        for (Account acc : accounts) {
            System.out.println(acc.toString());
        }
    }

    private static void handleDeposit() throws BankingException {
        System.out.print("Enter Account Number: ");
        String accNum = scanner.nextLine();
        System.out.print("Enter Amount to Deposit: ");
        double amount = Double.parseDouble(scanner.nextLine());
        
        bankSystem.deposit(accNum, amount);
        System.out.println("Deposit successful!");
    }

    private static void handleWithdraw() throws BankingException {
        System.out.print("Enter Account Number: ");
        String accNum = scanner.nextLine();
        System.out.print("Enter Amount to Withdraw: ");
        double amount = Double.parseDouble(scanner.nextLine());
        System.out.print("Enter PIN: ");
        String pin = scanner.nextLine();

        bankSystem.withdraw(accNum, amount, pin);
        System.out.println("Withdrawal successful!");
    }

    private static void handleTransfer() throws BankingException {
        System.out.print("Enter Your Account Number: ");
        String fromAcc = scanner.nextLine();
        System.out.print("Enter Destination Account Number: ");
        String toAcc = scanner.nextLine();
        System.out.print("Enter Amount to Transfer: ");
        double amount = Double.parseDouble(scanner.nextLine());
        System.out.print("Enter Your PIN: ");
        String pin = scanner.nextLine();

        bankSystem.transfer(fromAcc, toAcc, amount, pin);
        System.out.println("Transfer successful!");
    }

    private static void handleViewHistory() throws BankingException {
        System.out.print("Enter Account Number: ");
        String accNum = scanner.nextLine();
        Account acc = bankSystem.getAccount(accNum);
        
        // Only allow viewing history if it belongs to logged in user for simple security
        if (!acc.getUserId().equals(bankSystem.getLoggedInUser().getId())) {
             throw new BankingException("You do not have permission to view this account's history.");
        }

        List<Transaction> history = acc.getTransactionHistory();
        if (history.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        System.out.println("--- Transaction History ---");
        for (Transaction t : history) {
            System.out.println(t.toString());
        }
    }

    private static void handleApplyInterest() throws BankingException {
        System.out.print("Enter Savings Account Number: ");
        String accNum = scanner.nextLine();
        Account acc = bankSystem.getAccount(accNum);
        
        if (acc instanceof SavingsAccount) {
            ((SavingsAccount) acc).applyInterest();
            bankSystem.save();
            System.out.println("Interest applied successfully.");
        } else {
            System.out.println("Interest can only be applied to Savings Accounts.");
        }
    }
    
    private static void handleCloseAccount() throws BankingException {
        System.out.print("Enter Account Number to close: ");
        String accNum = scanner.nextLine();
        System.out.print("Enter PIN for confirmation: ");
        String pin = scanner.nextLine();
        
        // verify ownership
        Account acc = bankSystem.getAccount(accNum);
        if (!acc.getUserId().equals(bankSystem.getLoggedInUser().getId())) {
             throw new BankingException("You do not have permission to close this account.");
        }
        
        bankSystem.closeAccount(accNum, pin);
        System.out.println("Account closed successfully.");
    }
}
