
package com.trajectory.app.ui.budget;

import com.trajectory.app.controller.Controller;
import com.trajectory.app.model.Budget;
import com.trajectory.app.ui.components.ConfirmationDialog;
import com.trajectory.app.ui.components.Theme;
import com.trajectory.app.ui.components.UIComponents;

import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/**
 * Manages the creation, editing and deletion of monthly budgets.
 */
public class BudgetManagement extends VBox {

    private final Controller controller;
    private final Runnable onBudgetChanged;

    private final Label budgetName = new Label();
    private final Label status = new Label();

    private final Button createButton = new Button("Create Budget");
    private final Button editButton = new Button("Edit");
    private final Button deleteButton = new Button("Delete");

    private Budget selectedBudget;
    private int month;
    private int year;

    /**
     * Creates the budget management controls.
     *
     * @param controller application controller
     * @param onBudgetChanged action to refresh the budget page
     */
    public BudgetManagement(Controller controller,
                            Runnable onBudgetChanged) {

        this.controller = controller;
        this.onBudgetChanged = onBudgetChanged;

        setSpacing(5);

        budgetName.setStyle("-fx-font-size: 16px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: " + Theme.TEXT + ";");

        budgetName.setWrapText(true);
        status.setWrapText(true);

        UIComponents.stylePrimaryButton(
                createButton, Theme.BUDGET);

        UIComponents.styleSecondaryButton(editButton);
        UIComponents.styleSecondaryButton(deleteButton);

        for (Button button : List.of(
                createButton, editButton, deleteButton)) {

            button.setMaxWidth(Double.MAX_VALUE);
            button.setPrefHeight(30);
            HBox.setHgrow(button, Priority.ALWAYS);

            button.managedProperty().bind(
                    button.visibleProperty());
        }

        createButton.setOnAction(event -> openBudgetForm(false));
        editButton.setOnAction(event -> openBudgetForm(true));
        deleteButton.setOnAction(event -> deleteBudget());

        HBox actions = new HBox(6, editButton, deleteButton);

        actions.visibleProperty().bind(
                editButton.visibleProperty());

        actions.managedProperty().bind(
                actions.visibleProperty());

        getChildren().addAll(
                UIComponents.descriptionLabel("Active Budget"),
                budgetName, status, createButton, actions);
    }

    /**
     * Displays the saved budget for the selected period.
     *
     * @param month selected month
     * @param year selected year
     */
    public void setPeriod(int month, int year) {
        this.month = month;
        this.year = year;

        selectedBudget = null;
        int count = 0;

        for (Budget budget : controller.getBudgets()) {
            if (budget.getMonth() == month
                    && budget.getYear() == year) {
                selectedBudget = budget;
                count++;
            }
        }

        boolean exists = selectedBudget != null;

        budgetName.setText(exists
                ? getBudgetName(selectedBudget)
                : "No budget created");

        createButton.setVisible(!exists);
        editButton.setVisible(exists);
        deleteButton.setVisible(exists);

        editButton.setDisable(count != 1);
        deleteButton.setDisable(count != 1);

        if (count > 1) {
            budgetName.setText("Multiple budgets");
            showStatus("Multiple budgets exist.", true);
        } else {
            showStatus(exists
                    ? "Budget saved"
                    : "Create a monthly budget.", false);
        }
    }

    private String getBudgetName(Budget budget) {
        String name = budget.getName();

        if (name == null || name.isBlank()) {
            return "Monthly Budget";
        }

        return name;
    }

    private void openBudgetForm(boolean editing) {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle(editing
                ? "Edit Budget" : "Create Budget");

        if (getScene() != null) {
            dialog.initOwner(getScene().getWindow());
        }

        TextField name = new TextField(editing
                ? getBudgetName(selectedBudget) : "");

        name.setPromptText("e.g. Personal Budget");

        ComboBox<Month> months = new ComboBox<>();
        months.getItems().addAll(Month.values());
        months.setValue(Month.of(month));
        months.setMaxWidth(Double.MAX_VALUE);
        months.getStyleClass().add("budget-combo");

        months.setConverter(new StringConverter<Month>() {

            @Override
            public String toString(Month value) {
                return value == null ? ""
                        : value.getDisplayName(
                        TextStyle.FULL, Locale.US);
            }

            @Override
            public Month fromString(String text) {
                return null;
            }
        });

        TextField yearInput =
                new TextField(String.valueOf(year));

        Label error = new Label();

        UIComponents.styleTextField(name);
        UIComponents.styleTextField(yearInput);

        name.setPrefHeight(34);
        yearInput.setPrefHeight(34);
        months.setPrefHeight(34);

        error.setStyle("-fx-text-fill: "
                + Theme.WARNING + ";");

        error.setWrapText(true);

        error.visibleProperty().bind(
                error.textProperty().isNotEmpty());

        error.managedProperty().bind(
                error.visibleProperty());

        VBox form = new VBox(6,
                UIComponents.fieldLabel("Budget Name"),
                name,
                UIComponents.fieldLabel("Month"),
                months,
                UIComponents.fieldLabel("Year"),
                yearInput,
                error);

        DialogPane pane = dialog.getDialogPane();

        pane.setContent(form);
        pane.setPrefWidth(340);

        pane.setStyle("-fx-background-color: "
                + Theme.BG + ";");

        if (getScene() != null) {
            pane.getStylesheets().addAll(
                    getScene().getStylesheets());
        }

        java.net.URL stylesheet =
                getClass().getResource("/styles/budget.css");

        if (stylesheet != null) {
            pane.getStylesheets().add(
                    stylesheet.toExternalForm());
        }

        pane.getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL);

        Button save = (Button) pane.lookupButton(ButtonType.OK);
        Button cancel = (Button) pane.lookupButton(ButtonType.CANCEL);

        save.setText(editing ? "Save Changes" : "Create");

        UIComponents.stylePrimaryButton(save, Theme.BUDGET);
        UIComponents.styleSecondaryButton(cancel);

        save.addEventFilter(ActionEvent.ACTION, event -> {

            try {
                String newName = name.getText().trim();
                int newYear = Integer.parseInt(
                        yearInput.getText().trim());

                int newMonth = months.getValue().getValue();

                if (newName.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Enter a budget name.");
                }

                if (newYear < 1 || newYear > 9999) {
                    throw new IllegalArgumentException(
                            "Enter a valid year.");
                }

                for (Budget budget : controller.getBudgets()) {

                    if (budget != selectedBudget
                            && budget.getMonth() == newMonth
                            && budget.getYear() == newYear) {

                        throw new IllegalArgumentException(
                                "A budget already exists for this month.");
                    }
                }

                if (editing) {
                    controller.updateBudget(
                            selectedBudget,
                            newName, newMonth, newYear);
                } else {
                    controller.createBudget(
                            newName, newMonth, newYear);
                }

                onBudgetChanged.run();

                showStatus("Budget saved.", false);

            } catch (NumberFormatException exception) {
                error.setText("Enter a valid year.");
                event.consume();

            } catch (IllegalArgumentException exception) {
                error.setText(exception.getMessage());
                event.consume();

            } catch (RuntimeException exception) {
                error.setText("Could not save budget. Please retry.");
                event.consume();
            }
        });

        dialog.showAndWait();
    }

    private void deleteBudget() {
        if (selectedBudget == null) return;

        boolean confirmed = ConfirmationDialog.confirmDelete(
                this, "Delete Budget",
                getBudgetName(selectedBudget) + " and all its entries");

        if (!confirmed) return;

        try {
            controller.deleteBudget(selectedBudget);

            onBudgetChanged.run();
            showStatus("Budget deleted.", false);

        } catch (RuntimeException exception) {
            showStatus("Could not delete budget.", true);
        }
    }

    private void showStatus(String message, boolean error) {
        status.setStyle("-fx-font-size: 11px;"
                + "-fx-text-fill: "
                + (error ? Theme.WARNING : Theme.INCOME) + ";");

        status.setText(message);
    }
}
