
package com.trajectory.app.validation;

import com.trajectory.app.model.Investment;

import java.math.BigDecimal;

// Validates investment details using the shared Validator.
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

        try {
            checkValidation(Validator.validateName(
                    "Investment name", name));

            double balance = readMoney(
                    balanceText, "Current Balance");

            double contribution = readMoney(
                    contributionText, "Monthly Contribution");

            checkValidation(Validator.validateRate(
                    "Expected Return Rate", returnText));

            double returnRate =
                    Double.parseDouble(returnText.strip());

            Investment investment = new Investment(
                    balance, returnRate / 100,
                    contribution, name.strip());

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

        Result result = validate(
                name, balanceText, contributionText, returnText);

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

    // Uses the shared Validator and preserves monetary precision checks.
    private double readMoney(String text, String field) {

        checkValidation(Validator.validateMoney(field, text));

        BigDecimal value = new BigDecimal(text.strip());
        double number = value.doubleValue();

        if (value.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    field + " can have at most two decimal places.");
        }

        if (BigDecimal.valueOf(number).compareTo(value) != 0) {
            throw new IllegalArgumentException(
                    field + " is too large to save exactly.");
        }

        return number;
    }

    /**
     * Validates the projection period using the shared Validator.
     *
     * @param text projection period entered by the user
     * @return the validated projection period in whole years
     */
    public int readYears(String text) {

        checkValidation(Validator.validateTimePeriod(
                "Projection years", text, TimeCategory.YEAR));

        return Integer.parseInt(text.strip());
    }

    // Converts a validation error into an exception.
    private void checkValidation(String error) {
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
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
