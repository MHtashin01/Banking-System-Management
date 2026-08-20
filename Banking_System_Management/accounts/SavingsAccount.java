package accounts;

public class SavingsAccount extends BankAccount implements InterestBearing {
    private static final long serialVersionUID = 1L;
    private double minimumBalance;
    private static final double ANNUAL_INTEREST_RATE = 0.04; // 4% per year

    public SavingsAccount(String accountNumber, String accountHolderName, String pin, double balance, double minimumBalance) {
        super(accountNumber, accountHolderName, pin, balance);
        this.minimumBalance = minimumBalance;
    }

    @Override
    public double getInterestRate() { return ANNUAL_INTEREST_RATE; }

    /**
     * Credits one month's worth of interest to the account
     * and logs it as a transaction. Returns the amount credited.
     */
    @Override
    public double applyInterest() {
        double monthlyInterest = getBalance() * (ANNUAL_INTEREST_RATE / 12);
        setBalance(getBalance() + monthlyInterest);
        logTransaction("INTEREST", monthlyInterest, "Monthly interest credit");
        return monthlyInterest;
    }

    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        if (!isActive()) {
            throw new IllegalArgumentException("Account is frozen.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }
        if (getBalance() - amount < minimumBalance) {
            throw new InsufficientFundsException(
                String.format("Savings Rule Violation: Minimum balance limit is ৳%.2f. Current: ৳%.2f", minimumBalance, getBalance())
            );
        }
        setBalance(getBalance() - amount);
        logTransaction("WITHDRAW", amount, "Cash Withdrawal");
    }

    @Override
    public String getAccountType() { return "Savings"; }
}
