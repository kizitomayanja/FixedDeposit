import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Represents a single Fixed Deposit account.
 *
 * <p>Encapsulates the core attributes of a fixed deposit (principal,
 * annual interest rate, duration) and derives the maturity amount using
 * compound interest, compounded annually:</p>
 *
 * <pre>
 *     Maturity Amount = Principal * (1 + rate/100) ^ years
 * </pre>
 *
 * <p>Instances are effectively immutable after creation: all fields are
 * private and set only through the constructor, with read-only accessors
 * exposed to the rest of the application.</p>
 */
public final class FixedDeposit {

    private static int nextId = 1000;

    private final int depositId;
    private final String accountHolderName;
    private final BigDecimal principal;
    private final BigDecimal annualInterestRate; // percentage, e.g. 6.5 means 6.5%
    private final int durationInYears;
    private final LocalDate depositDate;
    private final BigDecimal maturityAmount;

    /**
     * Creates a new Fixed Deposit after validating all business rules.
     *
     * @param accountHolderName  name of the customer opening the deposit
     * @param principal          amount invested (must be positive, minimum enforced by caller/service)
     * @param annualInterestRate annual interest rate as a percentage (must be positive and reasonable)
     * @param durationInYears    duration of the deposit in whole years (must be positive)
     * @throws InvalidDepositException if any parameter violates business rules
     */
    public FixedDeposit(String accountHolderName, BigDecimal principal,
                         BigDecimal annualInterestRate, int durationInYears)
            throws InvalidDepositException {

        validateAccountHolderName(accountHolderName);
        validatePrincipal(principal);
        validateInterestRate(annualInterestRate);
        validateDuration(durationInYears);

        this.depositId = nextId++;
        this.accountHolderName = accountHolderName.trim();
        this.principal = principal;
        this.annualInterestRate = annualInterestRate;
        this.durationInYears = durationInYears;
        this.depositDate = LocalDate.now();
        this.maturityAmount = calculateMaturityAmount();
    }

    // ---------------------------------------------------------------
    // Validation helpers
    // ---------------------------------------------------------------

    private static void validateAccountHolderName(String name) throws InvalidDepositException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDepositException("Account holder name cannot be empty.");
        }
    }

    private static void validatePrincipal(BigDecimal principal) throws InvalidDepositException {
        if (principal == null || principal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidDepositException("Principal amount must be greater than zero.");
        }
        BigDecimal minimumPrincipal = BigDecimal.valueOf(1000);
        if (principal.compareTo(minimumPrincipal) < 0) {
            throw new InvalidDepositException(
                    "Principal amount must be at least " + minimumPrincipal + ".");
        }
    }

    private static void validateInterestRate(BigDecimal rate) throws InvalidDepositException {
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidDepositException("Interest rate must be greater than zero.");
        }
        BigDecimal maxReasonableRate = BigDecimal.valueOf(30);
        if (rate.compareTo(maxReasonableRate) > 0) {
            throw new InvalidDepositException(
                    "Interest rate seems unrealistic (must be <= " + maxReasonableRate + "%).");
        }
    }

    private static void validateDuration(int years) throws InvalidDepositException {
        if (years <= 0) {
            throw new InvalidDepositException("Duration must be at least 1 year.");
        }
        if (years > 50) {
            throw new InvalidDepositException("Duration cannot exceed 50 years.");
        }
    }

    // ---------------------------------------------------------------
    // Business logic
    // ---------------------------------------------------------------

    /**
     * Calculates the maturity amount using annual compound interest,
     * rounded to 2 decimal places (currency precision).
     */
    private BigDecimal calculateMaturityAmount() {
        // rateMultiplier = 1 + (rate / 100)
        BigDecimal rateMultiplier = BigDecimal.ONE.add(
                annualInterestRate.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP));

        BigDecimal amount = principal.multiply(rateMultiplier.pow(durationInYears));
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    /** @return the total interest earned over the deposit's lifetime. */
    public BigDecimal getInterestEarned() {
        return maturityAmount.subtract(principal).setScale(2, RoundingMode.HALF_UP);
    }

    // ---------------------------------------------------------------
    // Read-only accessors (encapsulation: no public setters)
    // ---------------------------------------------------------------

    public int getDepositId() {
        return depositId;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public BigDecimal getPrincipal() {
        return principal;
    }

    public BigDecimal getAnnualInterestRate() {
        return annualInterestRate;
    }

    public int getDurationInYears() {
        return durationInYears;
    }

    public LocalDate getDepositDate() {
        return depositDate;
    }

    public BigDecimal getMaturityAmount() {
        return maturityAmount;
    }

    public LocalDate getMaturityDate() {
        return depositDate.plusYears(durationInYears);
    }

    @Override
    public String toString() {
        return String.format(
                "Deposit #%d | Holder: %-15s | Principal: %,10.2f | Rate: %5.2f%% | " +
                "Duration: %2d yr(s) | Maturity: %,10.2f | Matures on: %s",
                depositId, accountHolderName, principal, annualInterestRate,
                durationInYears, maturityAmount, getMaturityDate());
    }
}
