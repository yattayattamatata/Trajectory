package com.trajectory.app.ui;

import com.trajectory.app.data.BudgetRepository;
import com.trajectory.app.model.Budget;
import com.trajectory.app.model.BudgetCategory;
import com.trajectory.app.model.BudgetEntry;
import com.trajectory.app.ui.components.Theme;
import com.trajectory.app.ui.components.UIComponents;
import com.trajectory.app.validation.BudgetEntryValidator;

import java.text.NumberFormat;

import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;

import javafx.util.StringConverter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

import javafx.beans.property.SimpleStringProperty;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;

import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;


// Displays monthly budgets and lets the user add income or expenses
public class BudgetPage extends VBox {

    private final NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);
    private final NumberFormat percent = NumberFormat.getPercentInstance(Locale.US);
    private final BudgetEntryValidator validator = new BudgetEntryValidator();
    private final BudgetRepository repository = new BudgetRepository();

    // Identifies the selected profile when creating a month's first entry
    private final int userID;

    // keeps the selected profile's saved monthly budgets
    private final List<Budget> budgets = new ArrayList<>();
    private int selectedYear = LocalDate.now().getYear();
    private final ComboBox<Month> monthSelector = new ComboBox<>();
    private final TextField yearField = new TextField();
    private final Label yearError = new Label();

    private final Label incomeLabel = new Label();
    private final Label expensesLabel = new Label();
    private final Label remainingLabel = new Label();
    private final Label usageLabel = new Label();
    private final ProgressBar usageBar = new ProgressBar();
    private final TableView<BudgetEntry> incomeTable = new TableView<>();
    private final TableView<BudgetEntry> expenseTable = new TableView<>();

    private final TextField descriptionField = new TextField();
    private final TextField amountField = new TextField();
    private final ComboBox<BudgetCategory> categorySelector = new ComboBox<>();
    private final DatePicker entryDatePicker = new DatePicker(LocalDate.now());
    private final Button addEntryButton = new Button("Add Entry");
    private final Label descriptionError = new Label();
    private final Label amountError = new Label();
    private final Label categoryError = new Label();
    private final Label entryStatus = new Label();

    /**
     * Builds the page for the selected profile
     *
     * @param userID the database identifier for the active profile
     */
    public BudgetPage(int userID) {

        this.userID = userID;
        setSpacing(12);
        setPadding(new Insets(25));
        VBox tables = new VBox(12, createEntryCard("Income Entries", incomeTable),
                createEntryCard("Expense Entries", expenseTable));
        HBox.setHgrow(tables, Priority.ALWAYS);
        HBox entries = new HBox(12, createAddEntryCard(), tables);
        entries.setFillHeight(false);

        getChildren().addAll(createBudgetHeader(), createSummaryRow(), entries);
        updateSummary(null);
    }

    /**
     * Loads the active user's budgets and refreshes the selected month
     *
     * @param newBudgets the monthly budgets available to the active user
     */
    public void setBudgets(List<Budget> newBudgets) {

        budgets.clear();
        budgets.addAll(newBudgets);
        refreshSelectedMonth();
    }

    /**
     * Refreshes the totals, usage, and entry tables for one budget
     *
     * @param budget the budget to display, or null to clear the page
     */
    public void updateSummary(Budget budget) {

        double income = 0;
        double expenses = 0;
        double remaining = 0;
        incomeTable.getItems().clear();
        expenseTable.getItems().clear();

        if (budget != null) {
            income = budget.calculateTotalIncome();
            expenses = budget.calculateTotalExpense();
            remaining = budget.calculateRemainingBudget();

            for (BudgetEntry entry : budget.getEntries()) {
                if (entry.getCategoryType() == BudgetCategory.Type.INCOME) {
                    incomeTable.getItems().add(entry);
                } else {
                    expenseTable.getItems().add(entry);
                }
            }
        }

        incomeLabel.setText(currency.format(income));
        expensesLabel.setText(currency.format(expenses));
        remainingLabel.setText(currency.format(remaining));

        double usage = 0;
        if (income > 0) {
            usage = expenses / income;
        }
        if (income == 0 && expenses > 0) {
            usageLabel.setText("No income");
        } else {
            usageLabel.setText(percent.format(usage));
        }
        usageBar.setProgress(Math.min(1, usage));
    }

    //Builds the title and the controls for filling out the monthly budget section
    private VBox createBudgetHeader() {

        Label title = UIComponents.sectionTitle("Budget");
        title.setStyle(title.getStyle() + " -fx-font-size: 26px;");
        title.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(title, Priority.ALWAYS);

        monthSelector.setPromptText("--Select Month--");
        monthSelector.getItems().addAll(Month.values());
        monthSelector.setConverter(displayText(this::monthName));
        monthSelector.valueProperty().addListener((observable,
                                                   oldMonth,
                                                   month) -> refreshSelectedMonth()
        );

        yearField.setText(Integer.toString(selectedYear));
        yearField.setPrefWidth(80);

        UIComponents.styleTextField(yearField);
        yearField.setOnAction(event -> applyBudgetYear());
        yearField.focusedProperty().addListener((observable,
                                                 wasFocused,
                                                 focused) -> {
            if (!focused) {
                applyBudgetYear();
            }
        }
        );

        configureFeedbackLabel(yearError, "#9C3152");
        yearError.setAlignment(Pos.CENTER_RIGHT);
        yearError.setMaxWidth(Double.MAX_VALUE);

        Label yearLabel = UIComponents.fieldLabel("Year");
        yearLabel.setLabelFor(yearField);
        HBox header = new HBox(8, title, monthSelector, yearLabel, yearField);
        header.setAlignment(Pos.CENTER_LEFT);
        return new VBox(4, header, yearError);
    }

    // Applies a valid year and keeps the current budgets visible if the input is invalid
    private void applyBudgetYear() {

        try {
            int year = Integer.parseInt(yearField.getText().strip());
            if (year >= 1 && year <= 9999) {
                yearError.setText("");

                if (year != selectedYear) {
                    selectedYear = year;
                    refreshSelectedMonth();
                }
                return;
            }
        } catch (NumberFormatException exception) {
            // The same message covers invalid number of years and years outside the range
        }
        yearError.setText("Enter a year between 1 and 9999.");
    }

    // Returns the stored budgets for the selected month and year
    private List<Budget> budgetsForMonth(Month month) {

        List<Budget> matches = new ArrayList<>();
        for (Budget budget : budgets) {
            if (budget.getYear() == selectedYear && budget.getMonth() == month.getValue()) {
                matches.add(budget);
            }
        }
        return matches;
    }

    // Displays every entry for the selected month, this can include older named budgets
    private void refreshSelectedMonth() {

        Month month = monthSelector.getValue();

        if (month == null) {
            updateSummary(null);
            return;
        }

        Budget summary = new Budget(monthName(month), month.getValue(), selectedYear);
        for (Budget budget : budgetsForMonth(month)) {
            for (BudgetEntry entry : budget.getEntries()) {
                summary.addEntry(entry);
            }
        }
        updateSummary(summary);
    }

    // Formats a month as a readable name for the dropdown and saved budget
    private String monthName(Month month) {

        return month.getDisplayName(TextStyle.FULL, Locale.US);
    }


    // Building the page so Monthly Summary and Budget Usage are next to each other
    private HBox createSummaryRow() {

        HBox tiles = new HBox(8,
                summaryTile("Income", incomeLabel, "#E1F1E8", Theme.GREEN_TEXT),
                summaryTile("Expenses", expensesLabel, "#F6E4EB", Theme.DARK),
                summaryTile("Remaining", remainingLabel, "#E7EDF8", "#315988"));
        VBox summary = createCard("Monthly Summary", tiles);
        HBox.setHgrow(summary, Priority.ALWAYS);

        usageLabel.setStyle("-fx-font-size: 19px; -fx-font-weight: bold;");
        usageBar.setMaxWidth(Double.MAX_VALUE);
        usageBar.setStyle("-fx-accent: " + Theme.PINK + ";");
        usageBar.setAccessibleText("Budget usage");
        VBox usage = createCard("Budget Usage", usageLabel, usageBar);
        usage.setPrefWidth(220);

        return new HBox(12, summary, usage);
    }

    // Takes one amount (Budget, Expense, Remaining) and places it below its title in a colored tile
    private VBox summaryTile(String title, Label amount, String background, String textColor) {

        amount.setStyle("-fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: "
                + textColor + ";");
        VBox tile = new VBox(4, UIComponents.fieldLabel(title), amount);
        tile.setAlignment(Pos.CENTER);
        tile.setPadding(new Insets(10));
        tile.setPrefWidth(180);
        tile.setMaxWidth(Double.MAX_VALUE);
        tile.setStyle("-fx-background-color: " + background + "; -fx-background-radius: 7;");
        HBox.setHgrow(tile, Priority.ALWAYS);

        return tile;
    }

    // Creates either entry table with the same three columns
    private VBox createEntryCard(String title, TableView<BudgetEntry> table) {
        table.setPlaceholder(new Label("No " + title.toLowerCase(Locale.US)));
        table.getColumns().add(entryColumn("Description", BudgetEntry::getDisplayDescription));
        table.getColumns().add(entryColumn("Amount", entry -> currency.format(entry.getAmount())));
        table.getColumns().add(entryColumn("Category", entry -> entry.getBudgetCategory().getGUIName()));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPrefHeight(150);

        return createCard(title, table);
    }

    // Creates a table column that displays the supplied text for each entry
    private TableColumn<BudgetEntry, String> entryColumn(String title,
                                                         Function<BudgetEntry, String> text) {

        TableColumn<BudgetEntry, String> column = new TableColumn<>(title);
        column.setCellValueFactory(row -> new SimpleStringProperty(text.apply(row.getValue()))
        );

        return column;
    }

    // Builds the form and connects its Add Entry button to validation and saving
    private VBox createAddEntryCard() {

        ToggleButton income = new ToggleButton("Income");
        ToggleButton expense = new ToggleButton("Expense");
        ToggleGroup types = new ToggleGroup();
        income.setToggleGroup(types);
        expense.setToggleGroup(types);
        income.setSelected(true);
        income.setOnAction(event -> chooseEntryType(income, expense, BudgetCategory.Type.INCOME));
        expense.setOnAction(event -> chooseEntryType(expense, income, BudgetCategory.Type.EXPENSE));

        descriptionField.setPromptText("e.g. Paycheck");
        amountField.setPromptText("0.00");
        UIComponents.styleTextField(descriptionField);
        UIComponents.styleTextField(amountField);
        categorySelector.setPromptText("Select a category");
        categorySelector.setConverter(displayText(BudgetCategory::getGUIName));
        categorySelector.setMaxWidth(Double.MAX_VALUE);
        chooseEntryType(income, expense, BudgetCategory.Type.INCOME);
        entryDatePicker.setMaxWidth(Double.MAX_VALUE);

        for (Label error : List.of(descriptionError, amountError, categoryError)) {
            configureFeedbackLabel(error, "#9C3152");
        }
        configureFeedbackLabel(entryStatus, Theme.DARK);
        UIComponents.stylePinkButton(addEntryButton);
        addEntryButton.setMaxWidth(Double.MAX_VALUE);
        addEntryButton.disableProperty().bind(monthSelector.valueProperty().isNull());
        addEntryButton.setOnAction(event -> addEntry());

        Label dateLabel = UIComponents.fieldLabel("Date (preview)");
        dateLabel.setLabelFor(entryDatePicker);
        VBox form = createCard("Add Entry", new HBox(6, income, expense),
                UIComponents.fieldLabel("Description"), descriptionField, descriptionError,
                UIComponents.fieldLabel("Amount"), amountField, amountError,
                UIComponents.fieldLabel("Category"), categorySelector, categoryError,
                dateLabel, entryDatePicker, addEntryButton, entryStatus);
        form.setMinWidth(210);

        return form;
    }

    // Highlights the chosen type and loads its categories
    private void chooseEntryType(ToggleButton chosen, ToggleButton other, BudgetCategory.Type type) {

        if (!chosen.isSelected()) {
            chosen.setSelected(true);

            return;
        }

        chosen.setStyle("-fx-background-color: " + Theme.PINK + "; -fx-text-fill: " + Theme.WHITE + ";");
        other.setStyle("-fx-background-color: " + Theme.BG + "; -fx-text-fill: " + Theme.DARK + ";");
        categorySelector.setValue(null);
        categorySelector.getItems().setAll(BudgetCategory.getCategories(type));
    }

    // Validates and saves an entry for the selected month and year
    private void addEntry() {

        Month month = monthSelector.getValue();

        if (month == null) {
            return;
        }

        entryStatus.setText("");
        applyBudgetYear();

        if (!yearError.getText().isEmpty()) {
            entryStatus.setText("Please correct the year before adding an entry.");
            return;
        }

        BudgetEntryValidator.Result result = validator.validate(
                descriptionField.getText(), amountField.getText(), categorySelector.getValue());
        descriptionError.setText(result.getDescriptionError());
        amountError.setText(result.getAmountError());
        categoryError.setText(result.getCategoryError());

        BudgetEntry entry = result.getEntry();

        if (entry == null) {
            return;
        }

        if (!saveEntry(month, entry)) {
            entryStatus.setText("Could not save the entry. Your input is ready to retry.");
            return;
        }

        refreshSelectedMonth();
        entryStatus.setText("Entry saved.");
        descriptionField.clear();
        amountField.clear();
        categorySelector.setValue(null);
    }

    // Saves the month and its first entry together or it updates an existing budget
    private boolean saveEntry(Month month, BudgetEntry newEntry) {

        List<Budget> matches = budgetsForMonth(month);
        Budget updated = new Budget(monthName(month) + " " + selectedYear,
                month.getValue(), selectedYear);

        // If several older budgets share this month, update the oldest budget
        Budget existing = null;

        for (Budget budget : matches) {
            if (existing == null || budget.getDatabaseID() < existing.getDatabaseID()) {
                existing = budget;
            }
        }

        if (existing != null) {
            updated.setName(existing.getName());
            updated.setDatabaseID(existing.getDatabaseID());
            for (BudgetEntry entry : existing.getEntries()) {
                updated.addEntry(new BudgetEntry(entry.getCustomDescription(),
                        entry.getBudgetCategory(), entry.getAmount()));
            }
        }
        updated.addEntry(newEntry);

        try {
            if (existing == null) {
                repository.save(userID, updated);
            } else {
                repository.update(updated);
            }
        } catch (RuntimeException exception) {
            return false;
        }

        if (existing == null) {
            budgets.add(updated);
        } else {
            budgets.set(budgets.indexOf(existing), updated);
        }
        return true;
    }


    // Adds a shared card heading followed by the supplied controls
    private VBox createCard(String title, Node... controls) {

        VBox card = UIComponents.createCard();
        card.getChildren().add(UIComponents.sectionTitle(title));
        card.getChildren().addAll(controls);
        return card;
    }

    // Shows feedback only when the label has a message
    private void configureFeedbackLabel(Label label, String color) {

        label.setStyle("-fx-text-fill: " + color + ";");
        label.setWrapText(true);
        label.visibleProperty().bind(label.textProperty().isNotEmpty());
        label.managedProperty().bind(label.visibleProperty());
    }

    // Supplies the readable label for each item in a selection-only dropdown
    private <T> StringConverter<T> displayText(Function<T, String> format) {

        return new StringConverter<T>() {

            /** {@inheritDoc} */
            @Override
            public String toString(T item) {

                return item == null ? "" : format.apply(item);
            }

            /** {@inheritDoc} */
            @Override
            public T fromString(String text) {

                return null;
            }
        };
    }
}
