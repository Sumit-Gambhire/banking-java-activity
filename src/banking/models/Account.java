package banking.models;

import banking.exceptions.InsufficientFundsException;
import banking.exceptions.InvalidPinException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public abstract class Account implements Serializable {
    private static final long serialVersionUID = 1L;

    protected String accountNumber;
    protected String userId;
    protected String accountHolderName;
    protected double balance;
    protected String pin;
    protected List<Transaction> transactionHistory;
    protected boolean isActive;

    public Account(String accountNumber, String userId, String accountHolderName, String pin) {
        this.accountNumber = accountNumber;
        this.userId = userId;
        this.accountHolderName = accountHolderName;
        this.pin = pin;
        this.balance = 0.0;
        this.transactionHistory = new ArrayList<>();
        this.isActive = true;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getUserId() {
        return userId;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public double getBalance() {
        return balance;
    }

    public boolean isActive() {
        return isActive;
    }

    public void verifyPin(String inputPin) throws InvalidPinException {
        if (!this.pin.equals(inputPin)) {
            throw new InvalidPinException("Invalid PIN.");
        }
    }

    public void deposit(double amount) {
        if (amount > 0 && isActive) {
            balance += amount;
            transactionHistory.add(new Transaction(Transaction.Type.DEPOSIT, amount, "Deposit to account"));
        }
    }

    public abstract void withdraw(double amount) throws InsufficientFundsException;

    protected void recordTransaction(Transaction transaction) {
        transactionHistory.add(transaction);
    }

    public List<Transaction> getTransactionHistory() {
        return transactionHistory;
    }

    public void closeAccount() {
        this.isActive = false;
    }
    
    public abstract String getAccountType();

    @Override
    public String toString() {
        return String.format("Account Number: %s | Type: %s | Name: %s | Balance: $%.2f | Status: %s",
                accountNumber, getAccountType(), accountHolderName, balance, isActive ? "Active" : "Closed");
    }
}
