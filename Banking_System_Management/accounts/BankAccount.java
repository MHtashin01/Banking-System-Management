package accounts;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public abstract class BankAccount implements Serializable {
    private static final long serialVersionUID = 1L;

    private String accountNumber;
    private String accountHolderName;
    private String pin;
    private double balance;
    private boolean isActive;
    private List<Transaction> transactionHistory;

    public BankAccount(String accountNumber, String accountHolderName, String pin, double balance) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.pin = pin;
        this.balance = balance;
        this.isActive = true;
        this.transactionHistory = new ArrayList<>();
        logTransaction("ACCOUNT_OPENING", balance, "Initial account creation deposit.");
    }

    public String getAccountNumber() { return this.accountNumber; }
    public String getAccountHolderName() { return this.accountHolderName; }
    public String getPin() { return this.pin; }
    public double getBalance() { return this.balance; }
    public boolean isActive() { return this.isActive; }
    public void setActive(boolean active) { this.isActive = active; }
    public List<Transaction> getTransactionHistory() { return this.transactionHistory; }

    protected void setBalance(double balance) { this.balance = balance; }

    public void logTransaction(String type, double amount, String memo) {
        this.transactionHistory.add(new Transaction(type, amount, this.balance, memo));
    }

    public void deposit(double amount) throws IllegalArgumentException {
        if (!isActive) {
            throw new IllegalArgumentException("Account is currently frozen/inactive.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than ৳0.00.");
        }
        this.balance += amount;
        logTransaction("DEPOSIT", amount, "Cash Deposit");
    }

    public abstract void withdraw(double amount) throws InsufficientFundsException;

    public void transferMoney(double amount, BankAccount targetAccount, String memo) throws InsufficientFundsException {
        if (!this.isActive) {
            throw new IllegalArgumentException("Source account is inactive.");
        }
        if (targetAccount == null) {
            throw new IllegalArgumentException("Target account does not exist.");
        }
        if (!targetAccount.isActive()) {
            throw new IllegalArgumentException("Target account is inactive.");
        }

        this.withdraw(amount);
        this.logTransaction("TRANSFER_OUT", amount, "Sent to Acc " + targetAccount.getAccountNumber() + " | " + memo);

        targetAccount.setBalance(targetAccount.getBalance() + amount);
        targetAccount.logTransaction("TRANSFER_IN", amount, "Received from Acc " + this.accountNumber + " | " + memo);
    }

    public abstract String getAccountType();

    /**
     * Returns the account number with all but the last 4 digits
     * masked out, e.g. "123456789012" -> "********9012".
     * Demonstrates String indexing/substring manipulation.
     */
    public String getMaskedAccountNumber() {
        String num = this.accountNumber.trim();
        if (num.length() <= 4) {
            return num;
        }
        int visibleFrom = num.length() - 4;
        StringBuilder masked = new StringBuilder();
        for (int i = 0; i < visibleFrom; i++) {
            masked.append('*');
        }
        masked.append(num.substring(visibleFrom));
        return masked.toString();
    }

    /**
     * Builds a human-readable statement of the full transaction
     * history using StringBuilder, rather than a raw text dump.
     */
    public String buildStatementText() {
        StringBuilder sb = new StringBuilder();
        sb.append("Statement for ").append(accountHolderName)
          .append(" (").append(getMaskedAccountNumber()).append(")").append(System.lineSeparator());
        sb.append("Account Type: ").append(getAccountType()).append(System.lineSeparator());
        sb.append("-".repeat(50)).append(System.lineSeparator());

        for (Transaction t : transactionHistory) {
            sb.append(String.format("%-19s %-14s %10.2f  Bal: %10.2f  %s",
                    t.getTimestamp(), t.getType(), t.getAmount(), t.getPostBalance(), t.getMemo()));
            sb.append(System.lineSeparator());
        }

        sb.append("-".repeat(50)).append(System.lineSeparator());
        sb.append("Current Balance: ৳").append(String.format("%.2f", balance));
        return sb.toString();
    }
}
