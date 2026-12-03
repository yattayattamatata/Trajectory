
package com.trajectory.app.ui;

import com.trajectory.app.model.Debt;
import com.trajectory.app.ui.components.UIComponents;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class DebtForm extends VBox {

    private final TextField nameField = new TextField();
    private final TextField balanceField = new TextField();
    private final TextField aprField = new TextField();
    private final TextField paymentField = new TextField();

    private final Button saveButton = new Button("+ Add Debt");
    private final Button clearButton = new Button("Clear");

    private final Label heading =
            UIComponents.sectionTitle("Add Debt");

    private final Label description =
            UIComponents.descriptionLabel(
                    "Enter your debt information below.");

    public DebtForm() {
        VBox card = UIComponents.createCard();

        card.setSpacing(10);
        card.setPadding(new Insets(16));
        card.setMinWidth(0);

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
            field.setPrefHeight(34);
            field.setMinHeight(34);
            field.setMaxWidth(Double.MAX_VALUE);
        }

        UIComponents.stylePinkButton(saveButton);
        UIComponents.styleSecondaryButton(clearButton);

        saveButton.setMaxWidth(Double.MAX_VALUE);
        clearButton.setMaxWidth(Double.MAX_VALUE);

        saveButton.setPrefHeight(36);
        clearButton.setPrefHeight(32);

        VBox header = new VBox(4, heading, description);

        VBox buttons = new VBox(6, saveButton, clearButton);
        buttons.setPadding(new Insets(4, 0, 0, 0));

        card.getChildren().addAll(
                header,
                createField("Debt Name", nameField),
                createField("Current Balance ($)", balanceField),
                createField("Interest Rate (APR %)", aprField),
                createField("Monthly Payment ($)", paymentField),
                buttons
        );

        getChildren().add(card);
    }

    // Groups a field label with its input field.
    private VBox createField(String label, TextField field) {
        return new VBox(4, UIComponents.fieldLabel(label), field);
    }

    public String getDebtName() {
        return nameField.getText().trim();
    }

    public String getBalance() {
        return balanceField.getText().trim();
    }

    public String getAPR() {
        return aprField.getText().trim();
    }

    public String getPayment() {
        return paymentField.getText().trim();
    }

    public Button getSaveButton() {
        return saveButton;
    }

    public Button getClearButton() {
        return clearButton;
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
    public void editDebt(Debt debt) {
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
    public void clearForm() {
        nameField.clear();
        balanceField.clear();
        aprField.clear();
        paymentField.clear();

        heading.setText("Add Debt");
        description.setText("Enter your debt information below.");

        saveButton.setText("+ Add Debt");
        clearButton.setText("Clear");
    }
}
