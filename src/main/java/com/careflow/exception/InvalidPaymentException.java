
package com.careflow.exception;

public class InvalidPaymentException extends HospitalException {

    private double attemptedAmount;
    private double remainingBalance;

    public InvalidPaymentException(double attemptedAmount,
                                   double remainingBalance,
                                   String message) {

        super("INVALID_PAYMENT", message);

        this.attemptedAmount = attemptedAmount;
        this.remainingBalance = remainingBalance;
    }

    public double getAttemptedAmount() {
        return attemptedAmount;
    }

    public double getRemainingBalance() {
        return remainingBalance;
    }
}
