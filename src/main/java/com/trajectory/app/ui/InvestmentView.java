package com.trajectory.app.ui;

import com.trajectory.app.data.InvestmentRepository;
import com.trajectory.app.model.Investment;
import com.trajectory.app.ui.components.ChartUtils;
import com.trajectory.app.ui.components.Theme;
import com.trajectory.app.ui.components.UIComponents;
import com.trajectory.app.validation.InvestmentValidator;

import java.text.NumberFormat;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;

import javafx.beans.property.SimpleStringProperty;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

// Displays, edits, projects investments for the current profile
public class InvestmentView extends ScrollPane {

    private final int userID;
    private final InvestmentRepository repository = new InvestmentRepository();
    private final InvestmentValidator validator = new InvestmentValidator();
    private final NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);

    // Keeps the yearly projections that are calculated during a specific session
    private final Map<Integer, List<Double>> projections = new HashMap<>();
    private final TableView<Investment> investments = new TableView<>();
    private Investment editing;

    // Add / Edit investment card
    private final TextField nameField = new TextField();
    private final TextField balanceField = new TextField();
    private final TextField contributionField = new TextField();
    private final TextField returnField = new TextField();
    private final TextField yearsField = new TextField();
    private final Button saveButton = new Button("Add Investment");
    private final Button cancelButton = new Button("Cancel Edit");
    private final Label feedback = new Label();

    // Plotting the range of numbers, and connecting the data points in a series
    private final NumberAxis yearsAxis = new NumberAxis(0, 1, 1);
    private final LineChart<Number, Number> chart = new LineChart<>(yearsAxis, new NumberAxis());

    // Growth projection card
    private final Label projectionTitle = UIComponents.sectionTitle("Growth Projection");
    private final Label projectionText = new Label("Select an investment to view its projection.");

    /**
     * Opens the selected profile's Investments page
     *
     * @param userID the identifier of the selected profile
     * @param openDashboard the action for the "Back to Dashboard" button
     */
    public InvestmentView(int userID, Runnable openDashboard) {

        this.userID = userID;
        VBox results = new VBox(12,
                createListCard(),
                createProjectionCard()
        );
        HBox.setHgrow(results, Priority.ALWAYS);

        HBox body = new HBox(12, createForm(), results);
        body.setFillHeight(false);

        VBox content = new VBox(12, createHeader(openDashboard), body);
        content.setPadding(new Insets(20));
        setFitToWidth(true);
        setStyle("-fx-background: #F8F9FB; -fx-background-color: #F8F9FB;");
        setContent(content);
        investments.getItems().setAll(repository.findByUserID(userID));
    }

    // Building the title and the navigation button
    private HBox createHeader(Runnable openDashboard) {

        Label title = UIComponents.sectionTitle("Investments");
        title.setStyle(title.getStyle() + " -fx-font-size: 26px;");
        VBox heading = new VBox(4,
                title
        );
        HBox.setHgrow(heading, Priority.ALWAYS);

        // Navigate back to the dashboard
        Button back = new Button("‹ Back to Dashboard");
        UIComponents.styleSecondaryButton(back);
        back.setOnAction(event -> openDashboard.run());
        HBox header = new HBox(12, heading, back);
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    // Builds the fields used for adding and editing investments
    private VBox createForm() {

        UIComponents.stylePinkButton(saveButton);
        saveButton.setMaxWidth(Double.MAX_VALUE);
        saveButton.setOnAction(event -> saveInvestment());

        UIComponents.styleSecondaryButton(cancelButton);
        cancelButton.setMaxWidth(Double.MAX_VALUE);
        cancelButton.setVisible(false);
        cancelButton.managedProperty().bind(cancelButton.visibleProperty());
        cancelButton.setOnAction(event -> clearForm());

        feedback.setWrapText(true);
        feedback.visibleProperty().bind(feedback.textProperty().isNotEmpty());
        feedback.managedProperty().bind(feedback.visibleProperty());

        VBox form = UIComponents.createCard();
        form.setPrefWidth(215);
        form.setMinWidth(195);
        form.getChildren().addAll(
                UIComponents.sectionTitle("Add / Edit Investment"),
                formField("Investment Name", "e.g. S&P 500", nameField),
                formField("Current Balance", "0.00", balanceField),
                formField("Monthly Contribution", "0.00", contributionField),
                formField("Expected Return Rate (%)", "0.0", returnField),
                formField("Time Period (years)", "Years", yearsField),
                feedback, saveButton, cancelButton
        );
        return form;
    }

    // Places a label above a styled text field
    private VBox formField(String title, String prompt, TextField field) {

        Label label = UIComponents.fieldLabel(title);
        label.setLabelFor(field);
        field.setPromptText(prompt);
        UIComponents.styleTextField(field);
        return new VBox(4, label, field);
    }

    /**
     * Builds the investment list that tracks all the investment information
     * and refreshes the chart when the user selects a row
     */

    private VBox createListCard() {

        investments.setPlaceholder(new Label("No investments added"));
        investments.setPrefHeight(170);

        investments.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        investments.getColumns().add(column("Name", Investment::getLabel));
        investments.getColumns().add(column("Balance", item -> currency.format(item.getBalance())));
        TableColumn<Investment, String> monthly = column("Monthly Contribution",
                item -> currency.format(item.getMonthlyContribution()));
        monthly.setMinWidth(133);
        investments.getColumns().add(monthly);
        investments.getColumns().add(column("Return",
                item -> String.format(Locale.US, "%.2f%%", item.getAPYDecimal() * 100)));
        investments.getColumns().add(column("Period", this::periodText));
        investments.getColumns().add(actionColumn());
        investments.getSelectionModel().selectedItemProperty().addListener(
                (observable,
                 previous,
                 selected) -> showProjection(selected)
        );

        // Building the card for the above investment information table
        VBox card = UIComponents.createCard();
        card.getChildren().addAll(UIComponents.sectionTitle("Investment List"), investments);
        return card;
    }

    // Creates one text column using the given value from each investment
    private TableColumn<Investment, String> column(String title, Function<Investment, String> value) {

        TableColumn<Investment, String> column = new TableColumn<>(title);
        column.setCellValueFactory(row -> new SimpleStringProperty(value.apply(row.getValue()))
        );
        column.setSortable(false);
        return column;
    }

    // Creating the choices (edit or delete) for the 'Actions' column in the investment list
    private TableColumn<Investment, Void> actionColumn() {

        TableColumn<Investment, Void> column = new TableColumn<>("Actions");
        column.setMinWidth(100);
        column.setMaxWidth(110);
        column.setSortable(false);
        column.setCellFactory(ignored -> new TableCell<Investment, Void>() {
            private final Button edit = new Button("Edit");
            private final Button delete = new Button("Delete");
            private final HBox buttons = new HBox(4, edit, delete);

            {
                edit.setOnAction(event -> editInvestment(getTableRow().getItem()));
                delete.setOnAction(event -> deleteInvestment(getTableRow().getItem()));
            }

            // {@inheritDoc}
            @Override
            protected void updateItem(Void item, boolean empty) {

                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(buttons);
                }
            }
        });
        return column;
    }

    // Uses the time period of the current projection, but only if the user has already calculated one
    private String periodText(Investment investment) {

        List<Double> balances = projections.get(investment.getDatabaseID());
        return balances == null ? "—" : balances.size() + " years";
    }

    // Saves form inputs before updating the table or chart
    private void saveInvestment() {

        InvestmentValidator.Result result = validator.validate(nameField.getText(),
                balanceField.getText(),
                contributionField.getText(),
                returnField.getText(),
                yearsField.getText()
        );

        if (result.investment() == null) {
            showFeedback(result.error(), true);
            return;
        }

        Investment investment = result.investment();
        List<Double> balances = investment.growthOverTime(result.years());
        if (!Double.isFinite(balances.getLast())
                || !Double.isFinite(investment.getMonthlyContribution() * 12 * result.years())) {
            showFeedback("Please choose a smaller balance, contribution, return, or period.", true);
            return;
        }

        try {
            if (editing == null) {
                repository.save(userID, investment);
            } else {
                investment.setDatabaseID(editing.getDatabaseID());
                repository.update(investment);
            }
        } catch (RuntimeException exception) {
            showFeedback("Could not save the investment. Please retry with the same inputs.", true);
            return;
        }

        projections.put(investment.getDatabaseID(), balances);

        if (editing == null) {
            investments.getItems().add(investment);
        } else {
            investments.getItems().set(investments.getItems().indexOf(editing), investment);
        }

        clearForm();
        investments.getSelectionModel().select(investment);
        showProjection(investment);
        showFeedback("Investment saved.", false);
    }

    // Fills the form with the values from the selected account
    private void editInvestment(Investment investment) {

        editing = investment;
        investments.getSelectionModel().select(investment);
        nameField.setText(investment.getLabel());
        balanceField.setText(Double.toString(investment.getBalance()));
        contributionField.setText(Double.toString(investment.getMonthlyContribution()));
        returnField.setText(java.math.BigDecimal.valueOf(investment.getAPYDecimal())
                .movePointRight(2).stripTrailingZeros().toPlainString());
        List<Double> balances = projections.get(investment.getDatabaseID());
        yearsField.setText(balances == null ? "" : Integer.toString(balances.size()));
        saveButton.setText("Save Changes");
        cancelButton.setVisible(true);
        feedback.setText("");
    }

    // Confirming the user actually wants to delete an investment before being removed from the database
    private void deleteInvestment(Investment investment) {

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete " + investment.getLabel() + "?", ButtonType.YES, ButtonType.CANCEL);

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.YES) {
            return;
        }

        try {
            repository.delete(investment);
        } catch (RuntimeException exception) {
            showFeedback("Could not delete the investment.", true);
            return;
        }
        projections.remove(investment.getDatabaseID());
        investments.getItems().remove(investment);
        if (editing == investment) {
            clearForm();
        }
        showProjection(investments.getSelectionModel().getSelectedItem());
        showFeedback("Investment deleted.", false);
    }

    // Resets the input fields for the next investment
    private void clearForm() {

        editing = null;
        nameField.clear();
        balanceField.clear();
        contributionField.clear();
        returnField.clear();
        yearsField.clear();
        feedback.setText("");
        cancelButton.setVisible(false);
        saveButton.setText("Add Investment");
    }

    // Displays feedback after each validation or database operation
    private void showFeedback(String message, boolean error) {

        feedback.setStyle("-fx-text-fill: " + (error ? "#9C3152" : Theme.DARK) + ";");
        feedback.setText(message);
    }

    // Builds the card that shows the selected account's projection (the actual growth projection chart)
    private VBox createProjectionCard() {

        yearsAxis.setLabel("Years");
        chart.getYAxis().setLabel("Balance (USD)");
        ChartUtils.styleLineChart(chart);
        chart.setStyle(chart.getStyle() + " CHART_COLOR_1: " + Theme.PINK + ";");
        chart.setPrefHeight(220);
        chart.setVisible(false);
        chart.managedProperty().bind(chart.visibleProperty());
        projectionText.setWrapText(true);

        VBox card = UIComponents.createCard();
        card.getChildren().addAll(projectionTitle, projectionText, chart);
        return card;
    }

    // Showing the selected investments balances and projections after being calculated
    private void showProjection(Investment investment) {

        chart.getData().clear();
        chart.setVisible(false);
        projectionTitle.setText("Growth Projection");

        if (investment == null) {
            projectionText.setText("Select an investment to view its projection.");
            return;
        }

        projectionTitle.setText("Growth Projection · " + investment.getLabel());
        List<Double> balances = projections.get(investment.getDatabaseID());

        if (balances == null) {
            projectionText.setText("Edit this investment and enter a time period to see its projection.");
            return;
        }

        int years = balances.size();
        double ending = balances.getLast();
        double contributions = investment.getMonthlyContribution() * 12 * years;
        double earnings = ending - investment.getBalance() - contributions;

        projectionText.setText("Ending balance: " + currency.format(ending)
                + "   |   Contributions: " + currency.format(contributions)
                + "   |   Estimated earnings: " + currency.format(earnings)
                + "\nEstimates based on entered values. This is NOT financial advice.");

        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>(0, investment.getBalance()));

        for (int year = 1; year <= years; year++) {
            series.getData().add(new XYChart.Data<>(year, balances.get(year - 1)));
        }
        yearsAxis.setUpperBound(years);
        yearsAxis.setTickUnit(Math.max(1, Math.ceil(years / 8.0)));
        chart.getData().add(series);
        chart.setVisible(true);
    }
}
