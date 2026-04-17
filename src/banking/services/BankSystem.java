package banking.services;

import banking.exceptions.AccountNotFoundException;
import banking.exceptions.BankingException;
import banking.exceptions.InsufficientFundsException;
import banking.exceptions.InvalidPinException;
import banking.models.Account;
import banking.models.CurrentAccount;
import banking.models.SavingsAccount;
import banking.models.Transaction;
import banking.models.User;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class BankSystem implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final String DATA_FILE = "bank_data.dat";

    private Map<String, User> usersByUsername;
    private Map<String, Account> accountsByNumber;
    private transient User loggedInUser; // Not serialized

    public BankSystem() {
        usersByUsername = new HashMap<>();
        accountsByNumber = new HashMap<>();
    }

    public static BankSystem load() {
        BankSystem loaded = (BankSystem) FileStorageService.loadFromFile(DATA_FILE);
        return loaded != null ? loaded : new BankSystem();
    }

    public void save() {
        FileStorageService.saveToFile(this, DATA_FILE);
    }

    public void registerUser(String username, String password) throws BankingException {
        if (usersByUsername.containsKey(username)) {
            throw new BankingException("Username already exists.");
        }
        User newUser = new User(username, password);
        usersByUsername.put(username, newUser);
        save();
    }

    public boolean login(String username, String password) {
        User user = usersByUsername.get(username);
        if (user != null && user.verifyPassword(password)) {
            loggedInUser = user;
            return true;
        }
        return false;
    }

    public void logout() {
        loggedInUser = null;
    }

    public User getLoggedInUser() {
        return loggedInUser;
    }

    public String generateAccountNumber() {
        Random rand = new Random();
        return String.format("%08d", rand.nextInt(100000000));
    }

    public void createAccount(String type, String name, String pin) throws BankingException {
        if (loggedInUser == null) throw new BankingException("Must be logged in.");

        String accNum;
        do {
            accNum = generateAccountNumber();
        } while (accountsByNumber.containsKey(accNum));

        Account newAccount;
        if (type.equalsIgnoreCase("savings")) {
            newAccount = new SavingsAccount(accNum, loggedInUser.getId(), name, pin, 3.5); // Default 3.5% interest
        } else if (type.equalsIgnoreCase("current")) {
            newAccount = new CurrentAccount(accNum, loggedInUser.getId(), name, pin, 500.0); // Default $500 overdraft limit
        } else {
            throw new BankingException("Invalid account type.");
        }

        accountsByNumber.put(accNum, newAccount);
        save();
        System.out.println("Account created successfully! Account Number: " + accNum);
    }

    public List<Account> getMyAccounts() {
        List<Account> myAccounts = new ArrayList<>();
        if (loggedInUser == null) return myAccounts;

        for (Account acc : accountsByNumber.values()) {
            if (acc.getUserId().equals(loggedInUser.getId()) && acc.isActive()) {
                myAccounts.add(acc);
            }
        }
        return myAccounts;
    }

    public Account getAccount(String accountNumber) throws AccountNotFoundException {
        Account acc = accountsByNumber.get(accountNumber);
        if (acc == null || !acc.isActive()) {
            throw new AccountNotFoundException("Account not found or is closed.");
        }
        return acc;
    }

    public void deposit(String accountNumber, double amount) throws BankingException {
        Account acc = getAccount(accountNumber);
        acc.deposit(amount);
        save();
    }

    public void withdraw(String accountNumber, double amount, String pin) throws BankingException {
        Account acc = getAccount(accountNumber);
        acc.verifyPin(pin);
        acc.withdraw(amount);
        save();
    }

    public void transfer(String fromAccountNumber, String toAccountNumber, double amount, String pin) throws BankingException {
        Account fromAcc = getAccount(fromAccountNumber);
        Account toAcc = getAccount(toAccountNumber);

        fromAcc.verifyPin(pin);
        fromAcc.withdraw(amount);
        toAcc.deposit(amount);

        // Update transaction descriptions for realism
        fromAcc.getTransactionHistory().set(fromAcc.getTransactionHistory().size() - 1,
                new Transaction(Transaction.Type.TRANSFER_OUT, amount, "Transfer to " + toAccountNumber));
        toAcc.getTransactionHistory().set(toAcc.getTransactionHistory().size() - 1,
                new Transaction(Transaction.Type.TRANSFER_IN, amount, "Transfer from " + fromAccountNumber));
        save();
    }
    
    public void closeAccount(String accountNumber, String pin) throws BankingException {
        Account acc = getAccount(accountNumber);
        acc.verifyPin(pin);
        // Withdraw any remaining balance
        if(acc.getBalance() > 0) {
        	System.out.println("Withdrawing remaining balance: $" + acc.getBalance());
        	acc.withdraw(acc.getBalance());
        }
        acc.closeAccount();
        save();
    }
}
