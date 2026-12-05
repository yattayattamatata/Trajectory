package com.trajectory.app.model;
import java.util.ArrayList;

/**
 * DebtPayoffResult is a helper class for Debt
 */

public class DebtPayoffResult {

    public enum PayoffStatus{ // Enum that holds the possible payoff statuses from a projection.
        PAYABLE,
        PAYMENT_TOO_LOW,
        EXCEEDS_MAXIMUM;
    }

    private PayoffStatus payoffStatus;
    private int monthsToPayoff;
    private double totalInterestPaid;
    private ArrayList<Double> monthlyBalance;



// Constructor
    /**
     * Private constructor used by impossiblePaymentTooLow, impossibleExceedsMaximum, and possible function to create helper objects.
     * @param payoffStatus Enum that holds payoff status (Payable, Payment too low, and Exceeds maximum period).
     * @param monthsToPayoff How many months until the new balance reaches zero.
     * @param totalInterestPaid Amount of interest paid.
     * @param monthlyBalance List of doubles that show monthly balance over time.
     */
    private DebtPayoffResult(PayoffStatus payoffStatus, int monthsToPayoff, double totalInterestPaid, ArrayList<Double> monthlyBalance){
        this.payoffStatus = payoffStatus;
        this.monthsToPayoff = monthsToPayoff;
        this.totalInterestPaid = totalInterestPaid;
        this.monthlyBalance = monthlyBalance;
    }


// Getters

    public PayoffStatus getPayoffStatus(){
        return payoffStatus;
    }

    public int getMonthsToPayoff() {
        return monthsToPayoff;
    }

    public double getTotalInterestPaid() {
        return totalInterestPaid;
    }

    public ArrayList<Double> getMonthlyBalance() {
        return monthlyBalance;
    }


// Calculations

    /**
     * Method used when a debt payoff is not possible because the payment is too low. Static so it can be called without an existing object; allowing the standardized object to be created.
     * @return Returns a standard impossible debt payoff object.
     */
    public static DebtPayoffResult impossiblePaymentTooLow(){
        return new DebtPayoffResult(PayoffStatus.PAYMENT_TOO_LOW, 0, 0.0, new ArrayList<Double>());
    }

    /**
     * Method used when a debt payoff is not possible because payment would take longer than the maximum projection period. Static so it can be called without an existing object; allowing the standardized object to be created.
     * @return Returns a standard impossible debt payoff object.
     */
    public static DebtPayoffResult impossibleExceedsMaximum(){
        return new DebtPayoffResult(PayoffStatus.EXCEEDS_MAXIMUM, 0, 0.0, new ArrayList<Double>());
    }

    /**
     * Method used when a debt payoff is possible. Static so it can be called without an existing object; allowing the standardized object to be created.
     * @param monthsToPayoff How many months until the new balance reaches zero.
     * @param totalInterestPaid Amount of interest paid.
     * @param monthlyBalance List of doubles that show monthly balance over time.
     * @return Returns the possible debt payoff object.
     */
    public static DebtPayoffResult possible(int monthsToPayoff, double totalInterestPaid, ArrayList<Double> monthlyBalance){
        return new DebtPayoffResult(PayoffStatus.PAYABLE, monthsToPayoff, totalInterestPaid, monthlyBalance);
    }

}
