package com.trajectory.app.ui;

import com.trajectory.app.controller.Controller;
import com.trajectory.app.model.Budget;
import com.trajectory.app.model.BudgetCategory;
import com.trajectory.app.model.BudgetEntry;
import com.trajectory.app.ui.components.IconUtils;
import com.trajectory.app.ui.components.Theme;
import com.trajectory.app.ui.components.UIComponents;
import com.trajectory.app.validation.BudgetEntryValidator;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * Displays the budget entry form and income and expense tables.
 * Uses the Controller to manage entries for the selected month.
 */
public class BudgetWorkspace extends HBox {

    private final Controller controller;
    private final Runnable onBudgetChanged;
    private final BudgetEntryValidator validator =
            new BudgetEntryValidator();

    private int month = LocalDate.now().getMonthValue();
    private int year = LocalDate.now().getYear();

    private BudgetEntry editing;
    private BudgetEntry deleting;

    private final TableView<BudgetEntry> incomeTable = new TableView<>();
    private final TableView<BudgetEntry> expenseTable = new TableView<>();

    private final Label incomeTotal = new Label();
    private final Label expenseTotal = new Label();

    private final Label formTitle =
            UIComponents.sectionTitle("Add Entry");

    private final TextField descriptionField = new TextField();
    private final TextField amountField = new TextField();

    private final ComboBox<BudgetCategory> categorySelector =
            new ComboBox<>();

    private final ToggleButton incomeButton = new ToggleButton("Income");
    private final ToggleButton expenseButton = new ToggleButton("Expense");

    private final Button saveButton = new Button("+ Add Entry");
    private final Button clearButton = new Button("Clear");

    private final Label descriptionError = new Label();
    private final Label amountError = new Label();
    private final Label categoryError = new Label();
    private final Label entryStatus = new Label();

    /**
     * Creates the budget entry workspace.
     *
     * @param controller application controller
     * @param periodCard budget period overview from BudgetPage
     * @param onBudgetChanged action to refresh the monthly summary
     */
    public BudgetWorkspace(Controller controller,
                           VBox periodCard,
                           Runnable onBudgetChanged) {

        this.controller = controller;
        this.onBudgetChanged = onBudgetChanged;

        setSpacing(12);
        setAlignment(Pos.TOP_LEFT);
        setFillHeight(true);
        setMinHeight(0);

        VBox form = createForm();

        VBox left = new VBox(10, form, periodCard);
        left.setPrefWidth(260);
        left.setMinWidth(240);
        left.setMaxWidth(280);

        form.setMaxHeight(Region.USE_PREF_SIZE);
        periodCard.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(periodCard, Priority.ALWAYS);

        VBox incomeCard = createEntryCard(
                "Income Entries", incomeTable,
                incomeTotal, Theme.INCOME);

        VBox expenseCard = createEntryCard(
                "Expense Entries", expenseTable,
                expenseTotal, Theme.EXPENSE);

        VBox tables = new VBox(10, incomeCard, expenseCard);
        tables.setMinHeight(0);

        VBox.setVgrow(incomeCard, Priority.ALWAYS);
        VBox.setVgrow(expenseCard, Priority.ALWAYS);
        HBox.setHgrow(tables, Priority.ALWAYS);

        getChildren().addAll(left, tables);
    }

    /**
     * Changes the active budget period.
     *
     * @param month selected month
     * @param year selected year
     */
    public void setPeriod(int month, int year) {
        this.month = month;
        this.year = year;
        clearForm();
    }

    /**
     * Updates the entry tables using the monthly budget.
     *
     * @param budget monthly budget summary
     */
    public void updateEntries(Budget budget) {
        incomeTable.getItems().clear();
        expenseTable.getItems().clear();

        if (budget != null) {
            for (BudgetEntry entry : budget.getEntries()) {
                if (entry.getCategoryType() == BudgetCategory.Type.INCOME) {
                    incomeTable.getItems().add(entry);
                } else {
                    expenseTable.getItems().add(entry);
                }
            }
        }

        double income = budget == null
                ? 0 : budget.calculateTotalIncome();

        double expenses = budget == null
                ? 0 : budget.calculateTotalExpense();

        incomeTotal.setText(UIComponents.formatMoney(income));
        expenseTotal.setText(UIComponents.formatMoney(expenses));

        refreshHighlights();
    }

    // ==================== ENTRY TABLES ====================

    private VBox createEntryCard(String title,
                                 TableView<BudgetEntry> table,
                                 Label total,
                                 String color) {

        table.getStyleClass().add("budget-table");
        table.setPlaceholder(
                new Label("No " + title.toLowerCase(Locale.US)));

        table.getColumns().add(entryColumn(
                "Description", BudgetEntry::getDisplayDescription));

        table.getColumns().add(entryColumn(
                "Amount",
                entry -> UIComponents.formatMoney(entry.getAmount())));

        table.getColumns().add(entryColumn(
                "Category",
                entry -> entry.getBudgetCategory().getGUIName()));

        table.getColumns().add(actionColumn());

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        table.setPrefHeight(120);
        table.setMinHeight(90);
        table.setMaxHeight(Double.MAX_VALUE);
        table.setFixedCellSize(36);
        table.setSelectionModel(null);

        table.setRowFactory(ignored -> new TableRow<BudgetEntry>() {
            @Override
            protected void updateItem(BudgetEntry entry, boolean empty) {
                super.updateItem(entry, empty);

                getStyleClass().removeAll(
                        "budget-editing", "budget-deleting");

                if (!empty && entry != null) {
                    if (entry == deleting) {
                        getStyleClass().add("budget-deleting");
                    } else if (entry == editing) {
                        getStyleClass().add("budget-editing");
                    }
                }
            }
        });

        total.setStyle("-fx-font-size: 16px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: " + color + ";");

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);

        HBox heading = new HBox(8,
                UIComponents.sectionTitle(title), space, total);

        heading.setAlignment(Pos.CENTER_LEFT);

        VBox card = createCard(8, heading, table);
        card.setMinHeight(130);
        card.setMaxHeight(Double.MAX_VALUE);

        VBox.setVgrow(table, Priority.ALWAYS);
        return card;
    }

    private TableColumn<BudgetEntry, String> entryColumn(
            String title, Function<BudgetEntry, String> text) {

        TableColumn<BudgetEntry, String> column =
                new TableColumn<>(title);

        column.setCellValueFactory(row ->
                new SimpleStringProperty(text.apply(row.getValue())));

        column.setSortable(false);
        return column;
    }

    private TableColumn<BudgetEntry, Void> actionColumn() {
        TableColumn<BudgetEntry, Void> column =
                new TableColumn<>("Actions");

        column.setMinWidth(90);
        column.setMaxWidth(110);
        column.setSortable(false);

        column.setCellFactory(ignored ->
                new TableCell<BudgetEntry, Void>() {

                    private final Button edit = actionButton(
                            "Edit entry", "budget-edit-button",
                            IconUtils.edit(Theme.BUDGET, 16));

                    private final Button delete = actionButton(
                            "Delete entry", "budget-delete-button",
                            IconUtils.delete(Theme.WARNING, 16));

                    private final HBox buttons = new HBox(8, edit, delete);

                    {
                        buttons.setAlignment(Pos.CENTER);

                        edit.setOnAction(event ->
                                editEntry(getTableRow().getItem()));

                        delete.setOnAction(event ->
                                deleteEntry(getTableRow().getItem()));
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        setGraphic(empty ? null : buttons);
                    }
                });

        return column;
    }

    // ==================== ENTRY FORM ====================

    private VBox createForm() {
        ToggleGroup types = new ToggleGroup();

        for (ToggleButton button : List.of(incomeButton, expenseButton)) {
            button.setToggleGroup(types);
            fixedHeight(button, 30);
            button.setPrefWidth(0);
            button.setMinWidth(0);
            button.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(button, Priority.ALWAYS);
        }

        incomeButton.setOnAction(event ->
                chooseEntryType(BudgetCategory.Type.INCOME));

        expenseButton.setOnAction(event ->
                chooseEntryType(BudgetCategory.Type.EXPENSE));

        amountField.setPromptText("0.00");

        for (TextField field : List.of(descriptionField, amountField)) {
            UIComponents.styleTextField(field);
            fixedHeight(field, 32);
        }

        categorySelector.setPromptText("Select a category");
        categorySelector.setMaxWidth(Double.MAX_VALUE);
        categorySelector.getStyleClass().add("budget-combo");

        categorySelector.setConverter(
                new StringConverter<BudgetCategory>() {
                    @Override
                    public String toString(BudgetCategory category) {
                        return category == null ? "" : category.getGUIName();
                    }

                    @Override
                    public BudgetCategory fromString(String text) {
                        return null;
                    }
                });

        chooseEntryType(BudgetCategory.Type.INCOME);

        for (Label error : List.of(
                descriptionError, amountError, categoryError)) {

            error.setStyle("-fx-text-fill: " + Theme.WARNING + ";");
            error.setWrapText(true);
            error.visibleProperty().bind(error.textProperty().isNotEmpty());
            error.managedProperty().bind(error.visibleProperty());
        }

        fixedHeight(entryStatus, 16);
        entryStatus.setStyle("-fx-font-size: 11px;");
        entryStatus.setTextOverrun(OverrunStyle.ELLIPSIS);

        entryStatus.textProperty().addListener((obs, old, message) ->
                entryStatus.setTooltip(
                        message.isEmpty() ? null : new Tooltip(message)));

        UIComponents.stylePrimaryButton(saveButton, Theme.BUDGET);
        UIComponents.styleSecondaryButton(clearButton);

        for (Button button : List.of(saveButton, clearButton)) {
            button.setMaxWidth(Double.MAX_VALUE);
            fixedHeight(button, 30);
        }

        saveButton.setOnAction(event -> saveEntry());
        clearButton.setOnAction(event -> clearForm());

        VBox form = createCard(4,
                formTitle,
                new HBox(6, incomeButton, expenseButton),
                UIComponents.fieldLabel("Description"),
                descriptionField, descriptionError,
                UIComponents.fieldLabel("Amount ($)"),
                amountField, amountError,
                UIComponents.fieldLabel("Category"),
                categorySelector, categoryError,
                saveButton, clearButton, entryStatus);

        form.setMinHeight(Region.USE_PREF_SIZE);
        return form;
    }

    private void chooseEntryType(BudgetCategory.Type type) {
        boolean income = type == BudgetCategory.Type.INCOME;

        incomeButton.setSelected(income);
        expenseButton.setSelected(!income);

        styleToggle(incomeButton, income, Theme.INCOME);
        styleToggle(expenseButton, !income, Theme.EXPENSE);

        categorySelector.setValue(null);
        categorySelector.getItems().setAll(
                BudgetCategory.getCategories(type));

        descriptionField.setPromptText(
                income ? "e.g. Paycheck" : "e.g. Groceries");
    }

    private void editEntry(BudgetEntry entry) {
        if (entry == null) return;

        editing = entry;
        chooseEntryType(entry.getCategoryType());

        descriptionField.setText(entry.getCustomDescription());
        amountField.setText(
                String.format(Locale.US, "%.2f", entry.getAmount()));

        categorySelector.setValue(entry.getBudgetCategory());

        formTitle.setText("Edit Entry");
        saveButton.setText("Save Changes");
        clearButton.setText("Cancel Edit");

        clearErrors();
        refreshHighlights();
    }

    // ==================== ENTRY OPERATIONS ====================

    private void saveEntry() {
        BudgetEntryValidator.Result result = validator.validate(
                descriptionField.getText(),
                amountField.getText(),
                categorySelector.getValue());

        descriptionError.setText(result.getDescriptionError());
        amountError.setText(result.getAmountError());
        categoryError.setText(result.getCategoryError());

        BudgetEntry entry = result.getEntry();
        if (entry == null) return;

        boolean wasEditing = editing != null;

        try {
            if (wasEditing) {
                Budget budget = controller.findEntryBudget(
                        month, year, editing);

                if (budget == null) {
                    showStatus("Could not find the selected entry.", true);
                    return;
                }

                controller.updateBudgetEntry(
                        budget, editing,
                        entry.getCustomDescription(),
                        entry.getBudgetCategory(),
                        entry.getAmount());

            } else {
                controller.addMonthlyEntry(month, year, entry);
            }

        } catch (RuntimeException exception) {
            showStatus("Could not save the entry. Please retry.", true);
            return;
        }

        clearForm();
        onBudgetChanged.run();

        showStatus(wasEditing
                ? "Changes saved successfully."
                : "Entry saved successfully.", false);
    }

    private void deleteEntry(BudgetEntry entry) {
        if (entry == null) return;

        Budget budget = controller.findEntryBudget(month, year, entry);
        if (budget == null) return;

        deleting = entry;
        refreshHighlights();

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete " + entry.getDisplayDescription() + "?",
                ButtonType.YES, ButtonType.CANCEL);

        confirmation.setHeaderText("Delete Entry");

        boolean confirmed = confirmation.showAndWait()
                .orElse(ButtonType.CANCEL) == ButtonType.YES;

        deleting = null;

        if (!confirmed) {
            refreshHighlights();
            return;
        }

        try {
            controller.deleteBudgetEntry(budget, entry);

        } catch (RuntimeException exception) {
            refreshHighlights();
            showStatus("Could not delete the entry.", true);
            return;
        }

        if (editing == entry) clearForm();

        onBudgetChanged.run();
        showStatus("Entry deleted successfully.", false);
    }

    private void clearForm() {
        editing = null;
        descriptionField.clear();
        amountField.clear();
        categorySelector.setValue(null);

        formTitle.setText("Add Entry");
        saveButton.setText("+ Add Entry");
        clearButton.setText("Clear");

        clearErrors();
        refreshHighlights();
    }

    private void clearErrors() {
        for (Label label : List.of(
                descriptionError, amountError,
                categoryError, entryStatus)) {

            label.setText("");
        }
    }

    private void refreshHighlights() {
        incomeTable.refresh();
        expenseTable.refresh();
    }

    private void showStatus(String message, boolean error) {
        entryStatus.setStyle("-fx-font-size: 11px;"
                + "-fx-text-fill: "
                + (error ? Theme.WARNING : Theme.INCOME) + ";");

        entryStatus.setText(message);
    }

    // ==================== UI HELPERS ====================

    private VBox createCard(double spacing, Node... children) {
        VBox card = UIComponents.createCard();
        card.setPadding(new Insets(12));
        card.setSpacing(spacing);
        card.getChildren().addAll(children);
        return card;
    }

    private void fixedHeight(Region region, double height) {
        region.setMinHeight(height);
        region.setPrefHeight(height);
        region.setMaxHeight(height);
    }

    private void styleToggle(ToggleButton button,
                             boolean selected, String color) {

        button.setStyle("-fx-background-color: "
                + (selected ? color : Theme.NEUTRAL_BG) + ";"
                + "-fx-text-fill: "
                + (selected ? Theme.BG : Theme.TEXT) + ";"
                + "-fx-background-radius: 7;");
    }

    private Button actionButton(String name, String style, Node graphic) {
        Button button = new Button();
        button.setGraphic(graphic);
        button.getStyleClass().add(style);
        button.setTooltip(new Tooltip(name));
        button.setAccessibleText(name);
        return button;
    }
}