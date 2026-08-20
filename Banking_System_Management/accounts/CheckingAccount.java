package accounts;

public class CheckingAccount extends BankAccount {
    private static final long serialVersionUID = 1L;
    private double overdraftLimit;

    public CheckingAccount(String accountNumber, String accountHolderName, String pin, double balance, double overdraftLimit) {
        super(accountNumber, accountHolderName, pin, balance);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (!isActive()) {
            throw new IllegalArgumentException("Account is frozen.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }
        if (getBalance() - amount < -overdraftLimit) {
            throw new InsufficientFundsException(
                String.format("Overdraft Exceeded: Maximum overdraft limit is ৳%.2f. Current: ৳%.2f", overdraftLimit, getBalance())
            );
        }
        setBalance(getBalance() - amount);
        logTransaction("WITHDRAW", amount, "Cash Withdrawal");
    }

    @Override
    public String getAccountType() { return "Checking"; }
}
