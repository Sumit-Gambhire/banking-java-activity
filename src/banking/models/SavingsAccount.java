package banking.models;

import banking.exceptions.InsufficientFundsException;

public class SavingsAccount extends Account {
    private static final long serialVersionUID = 1L;
    private double interestRate;

    public SavingsAccount(String accountNumber, String userId, String accountHolderName, String pin, double interestRate) {
        super(accountNumber, userId, accountHolderName, pin);
        this.interestRate = interestRate;
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (!isActive) {
            throw new IllegalStateException("Account is closed.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }
        if (balance < amount) {
            throw new InsufficientFundsException("Insufficient funds. Current balance: $" + balance);
        }
        balance -= amount;
        recordTransaction(new Transaction(Transaction.Type.WITHDRAWAL, amount, "Withdrawal from Saving Account"));
    }

    public void applyInterest() {
        if (isActive && balance > 0) {
            double interest = balance * (interestRate / 100);
            balance += interest;
            recordTransaction(new Transaction(Transaction.Type.INTEREST, interest, "Interest applied at " + interestRate + "%"));
        }
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }
}
