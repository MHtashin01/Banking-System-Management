package accounts;

/**
 * Contract for account types that can accrue interest.
 * Demonstrates a user-defined interface (separate from the
 * marker interface Serializable already used elsewhere).
 */
public interface InterestBearing {
    double getInterestRate();

    /**
     * Applies interest to the account and returns the interest
     * amount that was credited.
     */
    double applyInterest();
}
