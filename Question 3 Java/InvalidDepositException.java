/**
 * Thrown when a Fixed Deposit cannot be created because one or more
 * of its input parameters (principal, interest rate, duration) fail
 * business validation rules.
 */
public class InvalidDepositException extends Exception {

    public InvalidDepositException(String message) {
        super(message);
    }
}
