
package com.trajectory.app.validation;

import com.trajectory.app.model.Investment;
import com.trajectory.app.model.Limits;

import java.math.BigDecimal;

// Validates investment details and growth projection inputs
public class InvestmentValidator {

    /**
     * Checks the account fields before saving an investment.
     *
     * @param name the investment's name
     * @param balanceText the starting balance in dollars
     * @param contributionText the monthly contribution in dollars
     * @param returnText the estimated annual return as a percentage
     * @return the valid investment or an error message
     */
    public Result validate(String name, String balanceText,
                           String contributionText, String returnText) {

        if (name.isBlank()) {
            return new Result(null, 0, "Enter an investment name.");
        }

        try {
            double balance = readNumber(balanceText, "Current Balance", true);
            double contribution = readNumber(contributionText, "Monthly Contribution", true);
            double returnRate = readNumber(returnText, "Expected Return Rate", false);

            Investment investment = new Investment(
                    balance, returnRate / 100, contribution, name.strip());

            return new Result(investment, 0, "");

        } catch (IllegalArgumentException exception) {
            return new Result(null, 0, exception.getMessage());
        }
    }

    /**
     * Checks the account fields and the user-selected projection period.
     *
     * @param name the investment's name
     * @param balanceText the starting balance in dollars
     * @param contributionText the monthly contribution in dollars
     * @param returnText the estimated annual return as a percentage
     * @param yearsText the projection period in whole years
     * @return the valid account and period, or an error message
     */
    public Result validate(String name, String balanceText,
                           String contributionText, String returnText,
                           String yearsText) {

        Result result = validate(name, balanceText, contributionText, returnText);

        if (result.investment() == null) {
            return result;
        }

        try {
            int years = readYears(yearsText);
            return new Result(result.investment(), years, "");

        } catch (IllegalArgumentException exception) {
            return new Result(null, 0, exception.getMessage());
        }
    }

    // Reads a nonnegative number and checks the cents for dollar amounts
    private double readNumber(String text, String field, boolean dollars) {

        BigDecimal value;

        try {
            value = new BigDecimal(text.strip());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(field + " needs a valid number.");
        }

        double number = value.doubleValue();

        if (!Double.isFinite(number) || value.signum() < 0) {
            throw new IllegalArgumentException(
                    field + " must be zero or a positive number.");
        }

        if (dollars && value.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    field + " can have at most two decimal places.");
        }

        if (dollars && BigDecimal.valueOf(number).compareTo(value) != 0) {
            throw new IllegalArgumentException(
                    field + " is too large to save exactly.");
        }

        return number;
    }

    /**
     * Validates the projection period independently of the investment.
     * The period must be between 1 and 100 years per the Trajectory SRS.
     *
     * @param text projection period entered by the user
     * @return years the validated projection period in whole years
     */
    public int readYears(String text) {

        int years;

        try {
            years = Integer.parseInt(text.strip());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Enter a whole number of years from 1 to "
                            + Limits.MAX_PROJECTION_YEARS + ".");
        }

        if (years < 1 || years > Limits.MAX_PROJECTION_YEARS) {
            throw new IllegalArgumentException(
                    "Enter a whole number of years from 1 to "
                            + Limits.MAX_PROJECTION_YEARS + ".");
        }

        return years;
    }

    /**
     * Holds the validated account and optional projection period,
     * or a message to display.
     *
     * @param investment the validated account, or null when input is invalid
     * @param years the selected period, or zero when not provided or invalid
     * @param error the message explaining the invalid input
     */
    public record Result(Investment investment, int years, String error) {
    }
}
