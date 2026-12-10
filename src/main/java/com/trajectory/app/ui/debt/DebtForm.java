
package com.trajectory.app.ui.debt;

import com.trajectory.app.model.Debt;
import com.trajectory.app.validation.Validator;
import com.trajectory.app.ui.components.Theme;
import com.trajectory.app.ui.components.UIComponents;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Collects debt information and displays feedback for debt operations.
 */
public class DebtForm extends VBox {

    private final TextField nameField = new TextField();
    private final TextField balanceField = new TextField();
    private final TextField aprField = new TextField();
    private final TextField paymentField = new TextField();

    private final Button saveButton = new Button("+ Add Debt");
    private final Button clearButton = new Button("Clear");

    private final Label nameError = new Label();
    private final Label balanceError = new Label();
    private final Label aprError = new Label();
    private final Label paymentError = new Label();

    private final Label feedback = new Label();

    private final Label heading =
            UIComponents.sectionTitle("Add Debt");

    private final Label description =
            UIComponents.descriptionLabel(
                    "Enter your debt information below.");

    /**
     * Creates the debt form component.
     */
    public DebtForm() {
        VBox card = UIComponents.createCard();

        card.setSpacing(5);
        card.setPadding(new Insets(12));
        card.setMinWidth(0);
        card.setMinHeight(Region.USE_PREF_SIZE);

        nameField.setPromptText("e.g. Car Loan");
        balanceField.setPromptText("0.00");
        aprField.setPromptText("0.00");
        paymentField.setPromptText("0.00");

        TextField[] fields = {
                nameField, balanceField,
                aprField, paymentField
        };

        for (TextField field : fields) {
            UIComponents.styleTextField(field);
            field.setPrefHeight(32);
            field.setMinHeight(32);
            field.setMaxHeight(32);
            field.setMaxWidth(Double.MAX_VALUE);
        }

        UIComponents.stylePinkButton(saveButton);
        UIComponents.styleSecondaryButton(clearButton);

        for (Button button : new Button[]{saveButton, clearButton}) {
            button.setMaxWidth(Double.MAX_VALUE);
            button.setPrefHeight(32);
            button.setMinHeight(32);
            button.setMaxHeight(32);
        }

        // Displays success messages and validation errors.
        feedback.setStyle("-fx-font-size: 12px;");
        feedback.setWrapText(true);
        feedback.setMaxWidth(Double.MAX_VALUE);
        feedback.setMinHeight(18);
        feedback.setPrefHeight(Region.USE_COMPUTED_SIZE);

        VBox header = new VBox(4, heading, description);

        VBox buttons = new VBox(
                5, saveButton, clearButton, feedback);

        card.getChildren().addAll(
                header,
                createField("Debt Name", nameField, nameError),
                createField("Current Balance ($)", balanceField, balanceError),
                createField("Interest Rate (APR %)", aprField, aprError),
                createField("Monthly Payment ($)", paymentField, paymentError),
                buttons
        );

        getChildren().add(card);
    }

    // Groups a field label with its input field.
    private VBox createField(String label, TextField field, Label error) {
        error.setWrapText(true);
        error.setStyle("-fx-font-size: 11px; -fx-text-fill: " + Theme.WARNING + ";");
        setFieldError(error, null);
        return new VBox(4, UIComponents.fieldLabel(label), field, error);
    }

    /**
     * Validates all debt inputs using the shared validator.
     * @return true if all fields are valid
     */
    public boolean validateFields() {
        String name = Validator.validateName("Debt name", getDebtName());
        String balance = Validator.validateMoney("Balance", getBalance());
        String apr = Validator.validateRate("APR", getAPR());
        String payment = Validator.validatePayment("Monthly payment", getPayment());

        setFieldError(nameError, name);
        setFieldError(balanceError, balance);
        setFieldError(aprError, apr);
        setFieldError(paymentError, payment);

        return name == null && balance == null && apr == null && payment == null;
    }

    private void setFieldError(Label label, String message) {
        label.setText(message == null ? "" : message);
        label.setVisible(message != null);
        label.setManaged(message != null);
    }

    /**
     * Returns the entered debt name.
     * @return the trimmed debt name
     */
    public String getDebtName() {
        return nameField.getText().trim();
    }

    /**
     * Returns the entered balance as text.
     * @return the trimmed balance text
     */
    public String getBalance() {
        return balanceField.getText().trim();
    }

    /**
     * Returns the entered APR as text.
     * @return the trimmed APR text
     */
    public String getAPR() {
        return aprField.getText().trim();
    }

    /**
     * Returns the entered monthly payment as text.
     * @return the trimmed payment text
     */
    public String getPayment() {
        return paymentField.getText().trim();
    }

    /**
     * Returns the form save button.
     * @return the save button
     */
    public Button getSaveButton() {
        return saveButton;
    }

    /**
     * Returns the form clear button.
     * @return the clear button
     */
    public Button getClearButton() {
        return clearButton;
    }

    // Displays an error beneath the form buttons.
    /**
     * Displays an error message below the form buttons.
     * @param message the feedback message to display
     */
    public void showError(String message) {
        showFeedback(
                message == null || message.isBlank()
                        ? "Unable to complete the requested action."
                        : message,
                Theme.WARNING
        );
    }

    // Displays a successful operation beneath the form buttons.
    /**
     * Displays a success message below the form buttons.
     * @param message the feedback message to display
     */
    public void showSuccess(String message) {
        showFeedback(message, Theme.INCOME);
    }

    // Applies the appropriate feedback color and message.
    private void showFeedback(String message, String color) {
        feedback.setStyle("-fx-font-size: 12px;" +
                "-fx-text-fill: " + color + ";");

        feedback.setText(message);
    }

    /**
     * Clears the form feedback message.
     */
    public void clearFeedback() {
        feedback.setText("");
        setFieldError(nameError, null);
        setFieldError(balanceError, null);
        setFieldError(aprError, null);
        setFieldError(paymentError, null);
    }

    // Formats monetary values to two decimal places.
    private String formatAmount(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }

    // Displays at least two decimal places for APR.
    private String formatAPR(double apr) {
        DecimalFormat format = new DecimalFormat(
                "0.00",
                DecimalFormatSymbols.getInstance(Locale.US));

        format.setMaximumFractionDigits(340);

        return format.format(apr);
    }

    // Displays an existing debt for editing.
    /**
     * Fills the form with an existing debt for editing.
     * @param debt the debt to display or look up
     */
    public void editDebt(Debt debt) {
        clearFeedback();

        nameField.setText(debt.getLabel());

        balanceField.setText(formatAmount(debt.getBalance()));

        aprField.setText(formatAPR(debt.getAPRDecimal() * 100));

        paymentField.setText(formatAmount(debt.getMinimumPayment()));

        heading.setText("Edit Debt");
        description.setText("Update your existing debt.");

        saveButton.setText("Save Changes");
        clearButton.setText("Cancel Edit");
    }

    // Resets the form after saving or canceling.
    /**
     * Resets the debt form.
     */
    public void clearForm() {
        nameField.clear();
        balanceField.clear();
        aprField.clear();
        paymentField.clear();

        clearFeedback();

        heading.setText("Add Debt");
        description.setText("Enter your debt information below.");

        saveButton.setText("+ Add Debt");
        clearButton.setText("Clear");
    }
}
