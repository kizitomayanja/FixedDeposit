import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Service layer responsible for creating and managing {@link FixedDeposit}
 * instances. Acts as an in-memory repository for the lifetime of the
 * application, keeping the storage details separate from both the
 * domain model ({@link FixedDeposit}) and the presentation layer
 * ({@code FixedDepositApp}).
 */
public class FixedDepositService {

    private final List<FixedDeposit> deposits = new ArrayList<>();

    /**
     * Creates and stores a new fixed deposit.
     *
     * @throws InvalidDepositException if the supplied data fails validation
     */
    public FixedDeposit createDeposit(String accountHolderName, BigDecimal principal,
                                       BigDecimal interestRate, int durationInYears)
            throws InvalidDepositException {

        FixedDeposit deposit = new FixedDeposit(accountHolderName, principal, interestRate, durationInYears);
        deposits.add(deposit);
        return deposit;
    }

    /** @return an unmodifiable view of all deposits created so far. */
    public List<FixedDeposit> getAllDeposits() {
        return Collections.unmodifiableList(deposits);
    }

    public boolean hasDeposits() {
        return !deposits.isEmpty();
    }

    /** @return total principal invested across all deposits. */
    public BigDecimal getTotalPrincipalInvested() {
        return deposits.stream()
                .map(FixedDeposit::getPrincipal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** @return total maturity value across all deposits. */
    public BigDecimal getTotalMaturityValue() {
        return deposits.stream()
                .map(FixedDeposit::getMaturityAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
