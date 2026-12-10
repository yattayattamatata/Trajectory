
package com.trajectory.app.ui.investment;

import com.trajectory.app.ui.components.Theme;
import com.trajectory.app.validation.Validator;
import javafx.scene.control.Label;

import java.math.BigDecimal;

/**
 * Validates investment fields and displays individual error messages.
 */
public class InvestmentFieldErrors {

    private final Label nameError = createLabel();
    private final Label balanceError = createLabel();
    private final Label contributionError = createLabel();
    private final Label returnError = createLabel();

    // Creates a label for displaying validation errors.
    private Label createLabel() {
        Label label = new Label();

        label.setWrapText(true);
        label.setStyle("-fx-font-size: 11px;"
                + "-fx-text-fill: " + Theme.WARNING + ";");

        label.visibleProperty().bind(
                label.textProperty().isNotEmpty());

        label.managedProperty().bind(
                label.visibleProperty());

        return label;
    }

    /**
     * Validates each investment input independently.
     *
     * @param name investment name
     * @param balance current balance
     * @param contribution monthly contribution
     * @param rate expected annual return
     * @return true if all inputs are valid
     */
    public boolean validate(String name, String balance,
                            String contribution, String rate) {

        clear();

        setError(nameError, Validator.validateName(
                "Investment name", name));

        setError(balanceError, validateMoney(
                "Current Balance", balance));

        setError(contributionError, validateMoney(
                "Monthly Contribution", contribution));

        setError(returnError, Validator.validateRate(
                "Expected Return Rate", rate));

        return nameError.getText().isEmpty()
                && balanceError.getText().isEmpty()
                && contributionError.getText().isEmpty()
                && returnError.getText().isEmpty();
    }

    // Displays an error or clears the label if the input is valid.
    private void setError(Label label, String message) {
        label.setText(message == null ? "" : message);
    }

    // Preserves monetary precision requirements.
    private String validateMoney(String field, String text) {

        String error = Validator.validateMoney(field, text);

        if (error != null) {
            return error;
        }

        try {
            BigDecimal value = new BigDecimal(text.strip());

            if (value.stripTrailingZeros().scale() > 2) {
                return field
                        + " can have at most two decimal places.";
            }

            if (!Double.isFinite(value.doubleValue())
                    || BigDecimal.valueOf(value.doubleValue())
                    .compareTo(value) != 0) {

                return field + " is too large to save exactly.";
            }

        } catch (NumberFormatException exception) {
            return field + " must be a valid number.";
        }

        return "";
    }

    /**
     * Returns the investment name error label.
     *
     * @return name error label
     */
    public Label getNameError() {
        return nameError;
    }

    /**
     * Returns the balance error label.
     *
     * @return balance error label
     */
    public Label getBalanceError() {
        return balanceError;
    }

    /**
     * Returns the contribution error label.
     *
     * @return contribution error label
     */
    public Label getContributionError() {
        return contributionError;
    }

    /**
     * Returns the expected return error label.
     *
     * @return return error label
     */
    public Label getReturnError() {
        return returnError;
    }

    /**
     * Clears all individual validation messages.
     */
    public void clear() {
        nameError.setText("");
        balanceError.setText("");
        contributionError.setText("");
        returnError.setText("");
    }
}
