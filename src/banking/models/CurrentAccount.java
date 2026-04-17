package banking.models;

import banking.exceptions.InsufficientFundsException;

public class CurrentAccount extends Account {
    private static final long serialVersionUID = 1L;
    private double overdraftLimit;

    public CurrentAccount(String accountNumber, String userId, String accountHolderName, String pin, double overdraftLimit) {
        super(accountNumber, userId, accountHolderName, pin);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (!isActive) {
            throw new IllegalStateException("Account is closed.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }
        if (balance - amount < -overdraftLimit) {
            throw new InsufficientFundsException("Overdraft limit exceeded. Available balance: $" + balance + ", Overdraft Limit: $" + overdraftLimit);
        }
        balance -= amount;
        recordTransaction(new Transaction(Transaction.Type.WITHDRAWAL, amount, "Withdrawal from Current Account"));
    }

    @Override
    public String getAccountType() {
        return "Current";
    }
}
