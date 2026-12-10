
package com.trajectory.app.ui.investment;

import com.trajectory.app.controller.Controller;
import com.trajectory.app.model.Investment;
import com.trajectory.app.ui.components.ChartUtils;
import com.trajectory.app.ui.components.ConfirmationDialog;
import com.trajectory.app.ui.components.IconUtils;
import com.trajectory.app.ui.components.Theme;
import com.trajectory.app.ui.components.UIComponents;
import com.trajectory.app.validation.InvestmentValidator;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Displays, edits, and projects investments for the current profile.
 */
public class InvestmentView extends ScrollPane {

    private final Controller controller;
    private final InvestmentValidator validator = new InvestmentValidator();
    private final NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);
    private final TableView<Investment> investments = new TableView<>();

    private final InvestmentFieldErrors fieldErrors =
            new InvestmentFieldErrors();

    private Investment editing;

    // Investment form
    private final TextField nameField = new TextField();
    private final TextField balanceField = new TextField();
    private final TextField contributionField = new TextField();
    private final TextField returnField = new TextField();
    private final Button saveButton = new Button("+ Add Investment");
    private final Button cancelButton = new Button("Clear");
    private final Label feedback = new Label();

    // Investment overview
    private final Label totalInvested = new Label();
    private final Label monthlyContributions = new Label();
    private final Label activeInvestments = new Label();

    // Growth projection
    private final TextField periodField = new TextField();
    private final ComboBox<String> periodUnit = new ComboBox<>();
    private final Button projectButton = new Button("Project Growth");
    private final NumberAxis timeAxis = new NumberAxis(0, 1, 1);
    private final LineChart<Number, Number> chart =
            new LineChart<>(timeAxis, new NumberAxis());
    private final Label projectionText = new Label();

    private final InvestmentProjectionTable projectionTable =
            new InvestmentProjectionTable();

    // Growth summary
    private final Label projectionPeriod = new Label("NO PROJECTION");
    private final Label endingBalance = new Label("—");
    private final Label totalContributions = new Label("—");
    private final Label estimatedEarnings = new Label("—");

    /**
     * Opens the selected profile's Investments page.
     *
     * @param controller the controller for the active user
     * @param openDashboard the action for the Back to Dashboard button
     */
    public InvestmentView(Controller controller, Runnable openDashboard) {
        this.controller = controller;

        VBox overview = createInvestmentOverview();
        VBox leftColumn = new VBox(12, createForm(), overview);
        leftColumn.setPrefWidth(260);
        leftColumn.setMinWidth(240);
        leftColumn.setMaxWidth(280);
        VBox.setVgrow(overview, Priority.ALWAYS);

        VBox projection = createProjectionCard();
        HBox projectionRow = new HBox(12, projection, createGrowthSummary());
        HBox.setHgrow(projection, Priority.ALWAYS);

        VBox results = new VBox(12, createListCard(), projectionRow);
        results.setMinWidth(0);
        VBox.setVgrow(projectionRow, Priority.ALWAYS);

        HBox body = new HBox(12, leftColumn, results);
        body.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(results, Priority.ALWAYS);

        VBox content = new VBox(12, createHeader(openDashboard), body);
        content.setPadding(new Insets(18, 18, 8, 18));
        content.setStyle("-fx-background-color: " + Theme.BG + ";");
        VBox.setVgrow(body, Priority.ALWAYS);

        setFitToWidth(true);
        setFitToHeight(true);
        setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        setStyle("-fx-background: " + Theme.BG + ";"
                + "-fx-background-color: transparent;"
                + "-fx-padding: 0;");

        java.net.URL stylesheet = getClass().getResource("/styles/investment.css");
        if (stylesheet != null) {
            getStylesheets().add(stylesheet.toExternalForm());
        }

        setContent(content);
        refreshInvestments();
    }

    // Builds the page heading and navigation button
    private HBox createHeader(Runnable openDashboard) {
        Label title = new Label("Investments");
        styleValue(title, 28, Theme.TEXT);

        VBox heading = new VBox(4, title, UIComponents.descriptionLabel(
                "Manage your investments and track your projected growth."));

        HBox.setHgrow(heading, Priority.ALWAYS);

        Button back = new Button("‹ Back to Dashboard");
        UIComponents.styleSecondaryButton(back);
        back.setOnAction(event -> openDashboard.run());

        HBox header = new HBox(12, heading, back);
        header.setAlignment(Pos.CENTER_LEFT);

        return header;
    }

    // Builds the investment form
    private VBox createForm() {
        UIComponents.stylePrimaryButton(saveButton, Theme.INVESTMENT);
        UIComponents.styleSecondaryButton(cancelButton);

        for (Button button : new Button[]{saveButton, cancelButton}) {
            button.setMaxWidth(Double.MAX_VALUE);
            button.setPrefHeight(32);
            button.setMinHeight(32);
        }

        saveButton.setOnAction(event -> saveInvestment());
        cancelButton.setOnAction(event -> clearForm());

        // Reserves space for operation feedback
        feedback.setWrapText(true);
        feedback.setMinHeight(18);
        feedback.setPrefHeight(Region.USE_COMPUTED_SIZE);
        feedback.setStyle("-fx-font-size: 12px;");

        VBox form = UIComponents.createCard();
        form.setPadding(new Insets(12));
        form.setSpacing(5);
        form.setMinHeight(Region.USE_PREF_SIZE);

        form.getChildren().addAll(
                UIComponents.sectionTitle("Add / Edit Investment"),
                UIComponents.descriptionLabel("Enter your investment details."),

                formField("Investment Name", "e.g. S&P 500",
                        nameField, fieldErrors.getNameError()),

                formField("Current Balance ($)", "0.00",
                        balanceField, fieldErrors.getBalanceError()),

                formField("Monthly Contribution ($)", "0.00",
                        contributionField, fieldErrors.getContributionError()),

                formField("Expected Return Rate (%)", "0.00",
                        returnField, fieldErrors.getReturnError()),

                new VBox(5, saveButton, cancelButton),
                feedback
        );

        return form;
    }

    // Groups an input field with its label and validation message
    private VBox formField(String title, String prompt,
                           TextField field, Label error) {

        Label label = UIComponents.fieldLabel(title);
        label.setLabelFor(field);
        label.setWrapText(true);

        styleField(field, prompt);

        return new VBox(4, label, field, error);
    }

    private void styleField(TextField field, String prompt) {
        UIComponents.styleTextField(field);
        field.setPromptText(prompt);
        field.setPrefHeight(32);
        field.setMinHeight(32);
        field.setMaxHeight(32);
    }

    // Builds a purple card for investment statistics
    private VBox createPurpleCard() {
        VBox card = UIComponents.createCard();

        card.setPadding(new Insets(16));
        card.setSpacing(8);

        card.setStyle("-fx-background-color: " + Theme.INVESTMENT_BG + ";"
                + "-fx-background-radius: 16;"
                + "-fx-border-color: " + Theme.INVESTMENT_BORDER + ";"
                + "-fx-border-radius: 16;");

        return card;
    }

    private void styleValue(Label value, int size, String color) {
        value.setStyle("-fx-font-size: " + size + "px; -fx-font-weight: bold;"
                + "-fx-text-fill: " + color + ";");

        value.setWrapText(true);
        value.setMinHeight(Label.USE_PREF_SIZE);
    }

    private VBox statistic(String heading, Label value,
                           int size, String color) {

        styleValue(value, size, color);

        Label label = UIComponents.descriptionLabel(heading);
        label.setMinHeight(Label.USE_PREF_SIZE);

        VBox section = new VBox(4, label, value);
        section.setMinHeight(Region.USE_PREF_SIZE);

        return section;
    }

    private Region spacer() {
        Region space = new Region();
        VBox.setVgrow(space, Priority.ALWAYS);
        return space;
    }

    // Displays totals for the active profile
    private VBox createInvestmentOverview() {
        VBox card = createPurpleCard();
        card.setMinHeight(Region.USE_PREF_SIZE);

        Region divider = new Region();
        divider.setMinHeight(1);
        divider.setPrefHeight(1);
        divider.setMaxHeight(1);

        divider.setStyle("-fx-background-color: "
                + Theme.INVESTMENT_BORDER + ";");

        card.getChildren().addAll(
                UIComponents.sectionTitle("Investment Overview"),

                statistic("Total invested balance",
                        totalInvested, 28, Theme.INVESTMENT),

                divider,
                spacer(),

                statistic("Monthly contributions",
                        monthlyContributions, 19, Theme.TEXT),

                spacer(),

                statistic("Active investments",
                        activeInvestments, 19, Theme.TEXT)
        );

        return card;
    }

    private void updateOverview() {
        double contributions = 0;

        for (Investment investment : controller.getInvestments()) {
            contributions += investment.getMonthlyContribution();
        }

        totalInvested.setText(
                currency.format(controller.getTotalInvested()));

        monthlyContributions.setText(
                currency.format(contributions));

        activeInvestments.setText(
                String.valueOf(controller.getInvestments().size()));
    }

    // Builds the investment list
    private VBox createListCard() {
        investments.getStyleClass().add("investment-table");
        investments.setPlaceholder(new Label("No investments added"));
        investments.setPrefHeight(150);
        investments.setMinHeight(120);
        investments.setFixedCellSize(38);

        investments.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        investments.getColumns().add(
                column("Name", Investment::getLabel));

        investments.getColumns().add(column("Balance",
                item -> currency.format(item.getBalance())));

        TableColumn<Investment, String> monthly = column("Monthly",
                item -> currency.format(item.getMonthlyContribution()));

        monthly.setMinWidth(85);
        investments.getColumns().add(monthly);

        investments.getColumns().add(column("Return", item ->
                String.format(Locale.US, "%.2f%%",
                        item.getAPYDecimal() * 100)));

        investments.getColumns().add(actionColumn());

        investments.getSelectionModel().selectedItemProperty().addListener(
                (observable, previous, selected) ->
                        resetProjection(selected));

        VBox card = UIComponents.createCard();
        card.setPadding(new Insets(14));

        card.getChildren().addAll(
                UIComponents.sectionTitle("Investment List"),
                investments
        );

        return card;
    }

    private TableColumn<Investment, String> column(
            String title, Function<Investment, String> value) {

        TableColumn<Investment, String> column =
                new TableColumn<>(title);

        column.setCellValueFactory(
                row -> new SimpleStringProperty(
                        value.apply(row.getValue())));

        column.setSortable(false);

        return column;
    }

    // Creates the edit and delete buttons
    private TableColumn<Investment, Void> actionColumn() {
        TableColumn<Investment, Void> column =
                new TableColumn<>("Actions");

        column.setMinWidth(90);
        column.setMaxWidth(110);
        column.setSortable(false);

        column.setCellFactory(ignored -> new TableCell<Investment, Void>() {

            private final Button edit = new Button();
            private final Button delete = new Button();
            private final HBox buttons = new HBox(8, edit, delete);

            {
                edit.setGraphic(IconUtils.edit(Theme.INVESTMENT, 16));
                delete.setGraphic(IconUtils.delete(Theme.WARNING, 16));

                edit.getStyleClass().add("investment-edit-button");
                delete.getStyleClass().add("investment-delete-button");

                edit.setTooltip(new Tooltip("Edit investment"));
                delete.setTooltip(new Tooltip("Delete investment"));

                edit.setAccessibleText("Edit investment");
                delete.setAccessibleText("Delete investment");

                buttons.setAlignment(Pos.CENTER);

                edit.setOnAction(event ->
                        editInvestment(getTableRow().getItem()));

                delete.setOnAction(event ->
                        deleteInvestment(getTableRow().getItem()));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : buttons);
            }
        });

        return column;
    }

    // Saves an investment independently of its projection
    private void saveInvestment() {

        feedback.setText("");

        // Validates each field before attempting to save.
        if (!fieldErrors.validate(
                nameField.getText(),
                balanceField.getText(),
                contributionField.getText(),
                returnField.getText())) {
            return;
        }

        InvestmentValidator.Result result = validator.validate(
                nameField.getText(),
                balanceField.getText(),
                contributionField.getText(),
                returnField.getText());

        if (result.investment() == null) {
            showFeedback(feedback, result.error(), true);
            return;
        }

        Investment investment = result.investment();
        Investment saved;

        try {
            if (editing == null) {
                saved = controller.createInvestment(
                        investment.getLabel(),
                        investment.getBalance(),
                        investment.getAPYDecimal() * 100,
                        investment.getMonthlyContribution());

            } else {
                controller.updateInvestment(
                        editing,
                        investment.getLabel(),
                        investment.getBalance(),
                        investment.getAPYDecimal() * 100,
                        investment.getMonthlyContribution());

                saved = editing;
            }

        } catch (RuntimeException exception) {
            showFeedback(feedback,
                    "Could not save the investment. Please retry.", true);
            return;
        }

        refreshInvestments();
        clearForm();

        investments.getSelectionModel().select(saved);
        resetProjection(saved);

        showFeedback(feedback, "Investment saved.", false);
    }

    // Fills the form with the selected investment's values
    private void editInvestment(Investment investment) {
        if (investment == null) return;

        fieldErrors.clear();

        editing = investment;

        investments.getSelectionModel().select(investment);

        nameField.setText(investment.getLabel());

        balanceField.setText(
                Double.toString(investment.getBalance()));

        contributionField.setText(
                Double.toString(investment.getMonthlyContribution()));

        returnField.setText(
                java.math.BigDecimal.valueOf(investment.getAPYDecimal())
                        .movePointRight(2)
                        .stripTrailingZeros()
                        .toPlainString());

        saveButton.setText("Save Changes");
        cancelButton.setText("Cancel Edit");
        feedback.setText("");
    }

    // Uses the shared confirmation dialog before deleting an investment
    private void deleteInvestment(Investment investment) {
        if (investment == null) return;

        boolean confirmed = ConfirmationDialog.confirmDelete(
                this, "Delete Investment", investment.getLabel());

        if (!confirmed) return;

        try {
            controller.deleteInvestment(investment);

        } catch (RuntimeException exception) {
            showFeedback(feedback,
                    "Could not delete the investment.", true);
            return;
        }

        if (editing == investment) {
            clearForm();
        }

        refreshInvestments();

        showFeedback(feedback, "Investment deleted.", false);
    }

    // Refreshes the list and automatically selects a single investment
    private void refreshInvestments() {

        Investment selected =
                investments.getSelectionModel().getSelectedItem();

        investments.getItems().setAll(controller.getInvestments());

        if (investments.getItems().size() == 1) {

            investments.getSelectionModel().selectFirst();

        } else if (selected != null
                && investments.getItems().contains(selected)) {

            investments.getSelectionModel().select(selected);

        } else {

            investments.getSelectionModel().clearSelection();
        }

        investments.refresh();
        updateOverview();

        resetProjection(
                investments.getSelectionModel().getSelectedItem());
    }

    // Resets the investment form and clears validation messages
    private void clearForm() {

        fieldErrors.clear();

        editing = null;

        nameField.clear();
        balanceField.clear();
        contributionField.clear();
        returnField.clear();

        feedback.setText("");

        saveButton.setText("+ Add Investment");
        cancelButton.setText("Clear");
    }

    private void configureFeedback(Label label) {
        label.setWrapText(true);

        label.visibleProperty().bind(
                label.textProperty().isNotEmpty());

        label.managedProperty().bind(
                label.visibleProperty());
    }

    private void showFeedback(Label label,
                              String message, boolean error) {

        String color = label == projectionText
                ? Theme.MUTED : Theme.INCOME;

        label.setStyle("-fx-text-fill: "
                + (error ? Theme.WARNING : color)
                + "; -fx-font-size: 12px;");

        label.setText(message);
    }

    // Builds the growth projection card
    private VBox createProjectionCard() {

        timeAxis.setLabel("Years");
        chart.getYAxis().setLabel("Balance ($)");

        ChartUtils.styleLineChart(chart);

        chart.getStyleClass().add("investment-chart");

        chart.setStyle("CHART_COLOR_1: "
                + Theme.INVESTMENT + ";");

        chart.setAnimated(false);
        chart.setLegendVisible(false);
        chart.setPrefHeight(200);
        chart.setMinHeight(140);
        chart.setMaxHeight(Double.MAX_VALUE);

        Label periodLabel = UIComponents.fieldLabel("Time Period");
        periodLabel.setLabelFor(periodField);

        styleField(periodField, "1–100");

        periodField.setPrefWidth(76);
        periodField.setMinWidth(65);
        periodField.setMaxWidth(85);

        periodField.setOnAction(event ->
                calculateProjection());

        // Allows the user to choose months or years
        periodUnit.getItems().addAll("Years", "Months");
        periodUnit.setValue("Years");

        periodUnit.setPrefWidth(95);
        periodUnit.setMinHeight(32);
        periodUnit.setPrefHeight(32);
        periodUnit.setMaxHeight(32);

        periodUnit.setStyle(
                "-fx-background-color: " + Theme.BG + ";"
                        + "-fx-background-radius: 8;"
                        + "-fx-border-color: "
                        + Theme.INVESTMENT_BORDER + ";"
                        + "-fx-border-radius: 8;");

        periodUnit.setButtonCell(new ListCell<String>() {

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                setText(empty ? null : item);

                setStyle("-fx-text-fill: "
                        + Theme.TEXT + ";");
            }
        });

        periodUnit.setOnAction(event -> {

            periodField.clear();

            periodField.setPromptText(
                    "Months".equals(periodUnit.getValue())
                            ? "12–1200" : "1–100");

            resetProjection(
                    investments.getSelectionModel().getSelectedItem());
        });

        UIComponents.stylePrimaryButton(
                projectButton, Theme.INVESTMENT);

        projectButton.setPrefHeight(32);
        projectButton.setMinHeight(32);

        projectButton.setOnAction(event ->
                calculateProjection());

        HBox controls = new HBox(
                8, periodField, periodUnit, projectButton);

        controls.setAlignment(Pos.CENTER_LEFT);

        configureFeedback(projectionText);

        VBox card = UIComponents.createCard();
        card.setPadding(new Insets(14));

        card.getChildren().addAll(
                UIComponents.sectionTitle("Growth Projection"),

                new VBox(4, periodLabel, controls),

                projectionText,
                chart,

                UIComponents.sectionTitle("Growth Results"),
                projectionTable,

                UIComponents.descriptionLabel(
                        "Results are estimates and are not financial advice.")
        );

        VBox.setVgrow(chart, Priority.ALWAYS);

        return card;
    }

    // Requests the investment projection from the controller
    private void calculateProjection() {

        Investment investment =
                investments.getSelectionModel().getSelectedItem();

        if (investment == null) {
            showFeedback(projectionText,
                    "Select an investment first.", true);
            return;
        }

        boolean useMonths =
                "Months".equals(periodUnit.getValue());

        int period;

        resetProjection(investment);

        try {
            period = Integer.parseInt(
                    periodField.getText().strip());

        } catch (NumberFormatException exception) {

            showFeedback(projectionText, useMonths
                    ? "Enter a whole number from 12 to 1200 months."
                    : "Enter a whole number from 1 to 100 years.", true);

            return;
        }

        var activeUser = controller.getCurrentUser();

        showFeedback(projectionText,
                "Calculating projection...", false);

        controller.calculateInvestmentProjectionAsync(
                investment.getBalance(),
                investment.getAPYDecimal() * 100,
                investment.getMonthlyContribution(),
                period,
                useMonths,

                result -> {
                    if (controller.getCurrentUser() == activeUser
                            && getScene() != null
                            && investments.getSelectionModel()
                            .getSelectedItem() == investment) {

                        showProjection(investment, result, useMonths);
                    }
                },

                error -> {
                    if (controller.getCurrentUser() == activeUser
                            && getScene() != null) {

                        String message =
                                error instanceof IllegalArgumentException
                                        ? error.getMessage()
                                        : "Could not calculate the projection.";

                        showFeedback(projectionText, message, true);
                    }
                },

                this
        );
    }

    // Displays the calculated growth summary
    private VBox createGrowthSummary() {

        VBox card = createPurpleCard();

        card.setPrefWidth(220);
        card.setMinWidth(200);
        card.setMaxWidth(240);

        projectionPeriod.setStyle(
                "-fx-background-color: #392D52;"
                        + "-fx-background-radius: 6;"
                        + "-fx-padding: 5 8 5 8;"
                        + "-fx-font-size: 10px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: " + Theme.INVESTMENT + ";");

        card.getChildren().addAll(
                new VBox(8,
                        UIComponents.sectionTitle("Growth Summary"),
                        projectionPeriod),

                spacer(),

                statistic("Estimated Ending Balance",
                        endingBalance, 22, Theme.INVESTMENT),

                spacer(),

                statistic("Total Contributions",
                        totalContributions, 22, Theme.INVESTMENT),

                spacer(),

                statistic("Estimated Earnings",
                        estimatedEarnings, 22, Theme.INVESTMENT),

                spacer(),

                UIComponents.descriptionLabel(
                        "Estimated projection only. Not financial advice.")
        );

        return card;
    }

    // Clears the graph, table, and summary when the selection changes
    private void resetProjection(Investment investment) {

        chart.getData().clear();
        projectionTable.clearResults();
        chart.setTitle(null);

        boolean useMonths =
                "Months".equals(periodUnit.getValue());

        timeAxis.setLabel(useMonths ? "Months" : "Years");
        timeAxis.setUpperBound(useMonths ? 12 : 1);
        timeAxis.setTickUnit(useMonths ? 3 : 1);

        projectionPeriod.setText("NO PROJECTION");

        endingBalance.setText("—");
        totalContributions.setText("—");
        estimatedEarnings.setText("—");

        periodField.setDisable(investment == null);
        periodUnit.setDisable(investment == null);
        projectButton.setDisable(investment == null);

        showFeedback(projectionText, investment == null
                ? "Select an investment to view its projection."
                : "Selected: " + investment.getLabel(), false);
    }

    // Displays the results calculated by the investment model
    private void showProjection(
            Investment investment,
            Controller.InvestmentProjection result,
            boolean useMonths) {

        List<Double> balances = result.balances();
        int months = result.months();

        // The model returns annual balances and the final partial period.
        int expectedPoints =
                (int) Math.ceil(months / 12.0);

        if (balances == null
                || balances.size() != expectedPoints
                || balances.stream().anyMatch(
                value -> !Double.isFinite(value))) {

            showFeedback(projectionText,
                    "Could not display the calculated projection.", true);

            return;
        }

        projectionText.setText("");
        chart.setTitle(investment.getLabel());

        projectionPeriod.setText(useMonths
                ? months + "-MONTH PROJECTION"
                : (months / 12) + "-YEAR PROJECTION");

        endingBalance.setText(
                currency.format(result.endingBalance()));

        totalContributions.setText(
                currency.format(result.totalContributions()));

        estimatedEarnings.setText(
                currency.format(result.estimatedEarnings()));

        // Displays the starting balance followed by calculated balances.
        XYChart.Series<Number, Number> series =
                new XYChart.Series<>();

        series.getData().add(
                new XYChart.Data<>(0, result.startingBalance()));

        for (int i = 0; i < balances.size(); i++) {

            int elapsedMonths =
                    Math.min((i + 1) * 12, months);

            double elapsedTime = useMonths
                    ? elapsedMonths
                    : elapsedMonths / 12.0;

            series.getData().add(
                    new XYChart.Data<>(
                            elapsedTime, balances.get(i)));
        }

        double duration = useMonths
                ? months : months / 12.0;

        timeAxis.setLabel(useMonths ? "Months" : "Years");
        timeAxis.setUpperBound(duration);

        timeAxis.setTickUnit(
                Math.max(1, Math.ceil(duration / 8.0)));

        chart.getData().clear();
        chart.getData().add(series);

        // Displays the same calculated results in the projection table.
        projectionTable.displayResults(
                result.startingBalance(),
                balances,
                months,
                useMonths);
    }
}
