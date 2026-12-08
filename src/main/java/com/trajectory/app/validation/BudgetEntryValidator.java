
package com.trajectory.app.validation;

import com.trajectory.app.model.BudgetCategory;
import com.trajectory.app.model.BudgetEntry;

import java.math.BigDecimal;

// Checks the Add Entry form without depending on JavaFX.
public class BudgetEntryValidator {

    /**
     * Checks all three entry fields and creates an entry when they are valid.
     *
     * @param description the description typed by the user
     * @param amountText the amount typed by the user
     * @param category the selected budget category
     * @return the valid entry or the field errors
     */
    public Result validate(String description, String amountText,
                           BudgetCategory category) {

        String descriptionError = "";
        String amountError = "";
        String categoryError = "";
        double amount = 0;

        // Uses the shared Validator for descriptions.
        if (description == null || description.isBlank()) {
            descriptionError = "Enter a description.";
        } else {
            String error = Validator.validateName(
                    "Description", description);

            if (error != null) {
                descriptionError = error;
            }
        }

        // Checks that a budget category was selected.
        if (category == null) {
            categoryError = "Select a category.";
        }

        // Uses the shared Validator for monetary amounts.
        if (amountText == null || amountText.isBlank()) {
            amountError = "Enter an amount.";
        } else {
            String error = Validator.validateMoney(
                    "Amount", amountText);

            if (error != null) {
                amountError = error;
            } else {
                try {
                    BigDecimal entered =
                            new BigDecimal(amountText.strip());

                    amount = entered.doubleValue();

                    if (entered.stripTrailingZeros().scale() > 2) {
                        amountError = "Use at most two decimal places.";
                    } else if (!Double.isFinite(amount)
                            || BigDecimal.valueOf(amount)
                            .compareTo(entered) != 0) {

                        amountError = "Enter a smaller amount.";
                    }

                } catch (NumberFormatException exception) {
                    amountError = "Enter a valid number.";
                }
            }
        }

        BudgetEntry entry = null;

        if (descriptionError.isEmpty()
                && amountError.isEmpty()
                && categoryError.isEmpty()) {

            entry = new BudgetEntry(
                    description.strip(), category, amount);
        }

        return new Result(
                entry, descriptionError, amountError, categoryError);
    }

    // Stores the validated entry and individual field errors.
    public static class Result {

        private final BudgetEntry entry;
        private final String descriptionError;
        private final String amountError;
        private final String categoryError;

        private Result(BudgetEntry entry, String descriptionError,
                       String amountError, String categoryError) {

            this.entry = entry;
            this.descriptionError = descriptionError;
            this.amountError = amountError;
            this.categoryError = categoryError;
        }

        // Returns the validated entry, or null if a field is invalid.
        public BudgetEntry getEntry() {
            return entry;
        }

        // Returns the description error, or an empty string.
        public String getDescriptionError() {
            return descriptionError;
        }

        // Returns the amount error, or an empty string.
        public String getAmountError() {
            return amountError;
        }

        // Returns the category error, or an empty string.
        public String getCategoryError() {
            return categoryError;
        }
    }
}
