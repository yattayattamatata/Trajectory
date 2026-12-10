
package com.trajectory.app.ui.budget;

import com.trajectory.app.controller.Controller;
import com.trajectory.app.model.Budget;
import com.trajectory.app.model.BudgetCategory;
import com.trajectory.app.model.BudgetEntry;
import com.trajectory.app.ui.components.IconUtils;
import com.trajectory.app.ui.components.Theme;
import com.trajectory.app.ui.components.UIComponents;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.net.URL;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/**
 * Displays the monthly budget overview and coordinates
 * budget management and the budget entry workspace.
 */
public class BudgetPage extends VBox {

    private final Controller controller;
    private final BudgetWorkspace workspace;
    private final BudgetManagement budgetManagement;

    private final NumberFormat percent =
            NumberFormat.getPercentInstance(Locale.US);

    private int selectedYear = LocalDate.now().getYear();

    private final ComboBox<Month> monthSelector = new ComboBox<>();
    private final TextField yearField = new TextField();
    private final Label yearError = new Label();

    private final Label incomeLabel = new Label();
    private final Label expensesLabel = new Label();
    private final Label remainingLabel = new Label();
    private final Label usageLabel = new Label();

    private final Label selectedPeriod = new Label();
    private final Label incomeCount = new Label();
    private final Label expenseCount = new Label();

    private final ProgressBar usageBar = new ProgressBar();

    /**
     * Creates the budget page for the active profile.
     *
     * @param controller application controller
     * @param openDashboard action for returning to the dashboard
     */
    public BudgetPage(Controller controller, Runnable openDashboard) {
        this.controller = controller;

        budgetManagement = new BudgetManagement(
                controller, this::refreshAfterBudgetChange);

        setSpacing(10);
        setPadding(new Insets(18));
        setMinHeight(0);

        URL stylesheet = getClass().getResource("/styles/budget.css");

        if (stylesheet != null) {
            getStylesheets().add(stylesheet.toExternalForm());
        }

        workspace = new BudgetWorkspace(
                controller,
                createBudgetPeriodCard(),
                this::refreshSelectedMonth);

        VBox.setVgrow(workspace, Priority.ALWAYS);

        getChildren().addAll(
                createHeader(openDashboard),
                createSummaryRow(),
                workspace);

        refreshSelectedMonth();
    }

    private HBox createHeader(Runnable openDashboard) {
        Label title = UIComponents.sectionTitle("Budget");
        styleValue(title, 28, Theme.TEXT);

        VBox heading = new VBox(3, title,
                UIComponents.descriptionLabel(
                        "Manage your monthly income and expenses."));

        HBox.setHgrow(heading, Priority.ALWAYS);

        Button back = new Button("‹ Back to Dashboard");
        UIComponents.styleSecondaryButton(back);
        back.setOnAction(event -> openDashboard.run());

        return alignedRow(12, heading, back);
    }

    // ==================== PERIOD SELECTION ====================

    private HBox createPeriodSelector() {
        monthSelector.getItems().addAll(Month.values());
        monthSelector.setValue(LocalDate.now().getMonth());
        monthSelector.setPrefWidth(125);
        monthSelector.getStyleClass().add("budget-combo");

        monthSelector.setConverter(new StringConverter<Month>() {

            /**
             * Converts a month to its display name.
             *
             * @param month month to display
             * @return formatted month name
             */
            @Override
            public String toString(Month month) {
                return month == null ? "" : monthName(month);
            }

            /**
             * Prevents manual month conversion.
             *
             * @param text entered text
             * @return null because selection is required
             */
            @Override
            public Month fromString(String text) {
                return null;
            }
        });

        yearField.setText(String.valueOf(selectedYear));
        yearField.setPrefWidth(75);
        yearField.setMaxWidth(85);

        UIComponents.styleTextField(yearField);
        yearField.setMinHeight(32);
        yearField.setPrefHeight(32);
        yearField.setMaxHeight(32);

        yearError.setStyle("-fx-text-fill: " + Theme.WARNING + ";");
        yearError.setWrapText(true);
        yearError.visibleProperty().bind(
                yearError.textProperty().isNotEmpty());
        yearError.managedProperty().bind(
                yearError.visibleProperty());

        monthSelector.valueProperty().addListener(
                (obs, old, month) -> applyBudgetPeriod());

        yearField.textProperty().addListener(
                (obs, old, text) -> validateYear());

        yearField.setOnAction(event -> applyBudgetPeriod());

        yearField.focusedProperty().addListener(
                (obs, old, focused) -> {
                    if (!focused) applyBudgetPeriod();
                });

        HBox period = new HBox(8, monthSelector, yearField);
        period.setAlignment(Pos.CENTER_RIGHT);
        return period;
    }

    private boolean validateYear() {
        try {
            int year = Integer.parseInt(yearField.getText().strip());

            if (year >= 1 && year <= 9999) {
                yearError.setText("");

                workspace.setDisable(
                        monthSelector.getValue() == null
                                || year != selectedYear);

                return true;
            }
        } catch (NumberFormatException exception) {
            // Display the validation message below.
        }

        yearError.setText("Enter a year between 1 and 9999.");
        workspace.setDisable(true);
        return false;
    }

    private void applyBudgetPeriod() {
        if (!validateYear()) return;

        Month month = monthSelector.getValue();

        if (month == null) {
            workspace.setDisable(true);
            return;
        }

        selectedYear = Integer.parseInt(yearField.getText().strip());

        workspace.setPeriod(month.getValue(), selectedYear);
        workspace.setDisable(false);

        refreshSelectedMonth();
    }

    private String monthName(Month month) {
        return month.getDisplayName(TextStyle.FULL, Locale.US);
    }

    private void refreshSelectedMonth() {
        Month month = monthSelector.getValue();

        if (month == null) {
            selectedPeriod.setText("No month selected");
            updateSummary(null);
            return;
        }

        selectedPeriod.setText(
                monthName(month) + " " + selectedYear);

        Budget budget = controller.getMonthlySummary(
                month.getValue(), selectedYear);

        budgetManagement.setPeriod(
                month.getValue(), selectedYear);

        updateSummary(budget);
    }

    // Refreshes the workspace after a budget is changed.
    private void refreshAfterBudgetChange() {
        Month month = monthSelector.getValue();

        if (month != null) {
            workspace.setPeriod(month.getValue(), selectedYear);
            refreshSelectedMonth();
        }
    }

    // ==================== MONTHLY SUMMARY ====================

    /**
     * Refreshes the monthly totals and budget entry tables.
     *
     * @param budget budget containing the selected month's entries
     */
    public void updateSummary(Budget budget) {
        double income = budget == null
                ? 0 : budget.calculateTotalIncome();

        double expenses = budget == null
                ? 0 : budget.calculateTotalExpense();

        double remaining = budget == null
                ? 0 : budget.calculateRemainingBudget();

        incomeLabel.setText(UIComponents.formatMoney(income));
        expensesLabel.setText(UIComponents.formatMoney(expenses));
        remainingLabel.setText(UIComponents.formatMoney(remaining));

        int incomes = 0;
        int expenseEntries = 0;

        if (budget != null) {
            for (BudgetEntry entry : budget.getEntries()) {
                if (entry.getCategoryType() == BudgetCategory.Type.INCOME) {
                    incomes++;
                } else {
                    expenseEntries++;
                }
            }
        }

        incomeCount.setText(String.valueOf(incomes));
        expenseCount.setText(String.valueOf(expenseEntries));

        double usage = income > 0 ? expenses / income : 0;
        boolean noIncome = income == 0 && expenses > 0;

        usageLabel.setText(
                noIncome ? "No income" : percent.format(usage));

        usageBar.setProgress(
                noIncome ? 1 : Math.min(1, usage));

        workspace.updateEntries(budget);
    }

    private HBox createSummaryRow() {
        HBox tiles = new HBox(8,
                summaryTile("Income", incomeLabel,
                        Theme.INCOME_BG, Theme.INCOME),

                summaryTile("Expenses", expensesLabel,
                        Theme.EXPENSE_BG, Theme.EXPENSE),

                summaryTile("Remaining", remainingLabel,
                        Theme.BUDGET_BG, Theme.BUDGET));

        Label title = UIComponents.sectionTitle("Monthly Summary");
        title.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(title, Priority.ALWAYS);

        VBox summary = card(8,
                alignedRow(10, title, createPeriodSelector()),
                yearError, tiles);

        HBox.setHgrow(summary, Priority.ALWAYS);

        styleValue(usageLabel, 26, Theme.BUDGET);

        usageBar.setMaxWidth(Double.MAX_VALUE);
        usageBar.getStyleClass().add("budget-progress");
        usageBar.setAccessibleText("Budget usage");

        VBox usage = card(8,
                UIComponents.sectionTitle("Budget Usage"),
                usageLabel,
                usageBar,
                UIComponents.descriptionLabel(
                        "Income spent this month"));

        usage.setPrefWidth(220);
        usage.setMinWidth(190);
        usage.setMaxWidth(240);

        return new HBox(12, summary, usage);
    }

    private VBox summaryTile(String title, Label amount,
                             String background, String color) {

        styleValue(amount, 23, color);

        VBox tile = new VBox(4,
                UIComponents.descriptionLabel(title), amount);

        tile.setAlignment(Pos.CENTER_LEFT);
        tile.setPadding(new Insets(10));

        tile.setStyle("-fx-background-color: " + background + ";"
                + "-fx-background-radius: 10;");

        tile.setPrefWidth(0);
        tile.setMinWidth(0);
        tile.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(tile, Priority.ALWAYS);
        return tile;
    }

    // ==================== BUDGET PERIOD CARD ====================

    private VBox createBudgetPeriodCard() {
        styleValue(selectedPeriod, 22, Theme.BUDGET);
        styleValue(incomeCount, 18, Theme.INCOME);
        styleValue(expenseCount, 18, Theme.EXPENSE);

        Region horizontalSpace = new Region();
        HBox.setHgrow(horizontalSpace, Priority.ALWAYS);

        HBox heading = alignedRow(8,
                UIComponents.sectionTitle("Budget Period"),
                horizontalSpace,
                IconUtils.budget(Theme.BUDGET, 18));

        VBox period = new VBox(2,
                UIComponents.descriptionLabel("Selected month"),
                selectedPeriod);

        Region divider = new Region();
        divider.setMinHeight(1);
        divider.setPrefHeight(1);
        divider.setMaxHeight(1);

        divider.setStyle("-fx-background-color: "
                + Theme.BUDGET_BORDER + ";");

        VBox income = new VBox(2,
                UIComponents.descriptionLabel("Income entries"),
                incomeCount);

        VBox expenses = new VBox(2,
                UIComponents.descriptionLabel("Expense entries"),
                expenseCount);

        for (VBox section : List.of(income, expenses)) {
            section.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(section, Priority.ALWAYS);
        }

        Region space = new Region();
        VBox.setVgrow(space, Priority.ALWAYS);

        VBox periodCard = card(6,
                heading, period, budgetManagement,
                space, divider,
                new HBox(12, income, expenses));

        periodCard.setMinHeight(200);
        periodCard.setPrefHeight(230);

        periodCard.setStyle(
                "-fx-background-color: " + Theme.BUDGET_BG + ";"
                        + "-fx-background-radius: 16;"
                        + "-fx-border-color: " + Theme.BUDGET_BORDER + ";"
                        + "-fx-border-radius: 16;");

        return periodCard;
    }

    // ==================== UI HELPERS ====================

    private VBox card(double spacing, Node... children) {
        VBox card = UIComponents.createCard();
        card.setPadding(new Insets(12));
        card.setSpacing(spacing);
        card.getChildren().addAll(children);
        return card;
    }

    private HBox alignedRow(double spacing, Node... children) {
        HBox row = new HBox(spacing, children);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void styleValue(Label label, int size, String color) {
        label.setStyle("-fx-font-size: " + size + "px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: " + color + ";");
    }
}
