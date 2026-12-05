package com.trajectory.app.model;
import java.util.ArrayList;

/**
 * Investment class representing a single investment or savings account.
 */

public class Investment {
    private double balance, // Principal amount for investment.
                   apyDecimal, // APY as a decimal (5% = 0.05).
                   monthlyContribution; // Monthly contribution.

    private String label; // Title for this investment.

    private int databaseID = 0; // Object's database ID, default is 0, set once added to SQLite. Nothing else should change this.


//Constructor
    /**
     * Constructs an investment object representing a single investment or savings account.
     * @param balance Principal amount on an investment.
     * @param apyDecimal APY as a decimal (5% = 0.05).
     * @param monthlyContribution Monthly contribution.
     * @param label Title for this investment.
     */
    public Investment(double balance, double apyDecimal, double monthlyContribution, String label){
        this.balance = balance;
        this.apyDecimal = apyDecimal;
        this.monthlyContribution = monthlyContribution;
        this.label = label;
    }


// Getters

    /**
     * Get balance for investment.
     * @return Balance of investment.
     */
    public double getBalance(){return balance;}

    /**
     * Get APY for investment.
     * @return APY of investment as decimal (5% = 0.05).
     */
    public double getAPYDecimal(){return apyDecimal;}

    /**
     * Get monthly contribution for investment.
     * @return Monthly contribution of investment.
     */
    public double getMonthlyContribution(){return monthlyContribution;}

    /**
     * Get label for investment.
     * @return Label of investment.
     */
    public String getLabel(){return label;}

    /**
     * Get database id for investment.
     * @return Database id of investment.
     */
    public int getDatabaseID(){return databaseID;}


// Setters

    /**
     * Set balance of an investment.
     * @param newBalance New value for balance of an investment.
     */
    public void setBalance(double newBalance){
        this.balance = newBalance;
    }

    /**
     * Set APY of an investment.
     * @param newAPY New APY of investment as decimal (5% = 0.05).
     */
    public void setAPYDecimal(double newAPY){
        this.apyDecimal = newAPY;
    }

    /**
     * Set monthly contribution of an investment.
     * @param newMonthlyContribution New monthly contribution of an investment.
     */
    public void setMonthlyContribution(double newMonthlyContribution){
        this.monthlyContribution = newMonthlyContribution;
    }

    /**
     * Set label of an investment.
     * @param newLabel New label of an investment.
     */
    public void setLabel(String newLabel){
        this.label = newLabel;
    }

   /**
     * Set database id of an investment. DB USE ONLY!
     * @param newDatabaseID New database id of an investment.
     */
    public void setDatabaseID(int newDatabaseID){
        this.databaseID = newDatabaseID;
    }


// Calculations
    /**
     * Method that will convert a year value to a month value.
     * @param years Number of years.
     * @return Number of months as an integer.
     */
    private int yearsToMonths(double years){
        return (int)Math.round(years * 12.0);
    }

    /**
     * Method that projects this investment's balance over time (assuming constant contributions).
     * @param years Number of years (decimals are valid) to project growth.
     * @return Balance at end of each year plus the final period.
     */
    public ArrayList<Double> growthOverTime(double years){
        CompoundInterestCalculator calculator = new CompoundInterestCalculator(balance, apyDecimal, monthlyContribution, 12, years);

        return calculator.getBalanceOverTime();
    }

    /**
     * Method that will get the final balance of an investment.
     * @param years Number of years (decimals are valid) for an investment.
     * @return Final balance of the investment.
     */
    public double calculateFinalBalance(double years){
        ArrayList<Double> balances = growthOverTime(years);

        if (balances.isEmpty()) { // Check to ensure there are values in list, otherwise return starting balance.
            return balance;
        }
        else{ // Return last value in the list.
            return balances.getLast();
        }
    }

    /**
     * Method that will get the total contributions for an investment.
     * @param years Number of years (decimals are valid) for an investment.
     * @return Total amount user contributes for an investment.
     */
    public double calculateTotalContributions(double years){
        return yearsToMonths(years) * monthlyContribution;
    }

    /**
     * Method that will get the total amount a user gains by investing.
     * @param years Number of years (decimals are valid) for an investment.
     * @return Amount user made from investing (as opposed to keeping cash with no interest). Total balance - starting balance - user contributions. Any results less than half a cent are 0.
     */
    public double calculateEarnings(double years){
        double earnings = calculateFinalBalance(years) - balance - calculateTotalContributions(years);
        if (Math.abs(earnings) < 0.005){return 0.00;}
        else{ return earnings;}
    }

}
