
package com.trajectory.app.ui.debt;

import com.trajectory.app.model.Debt;
import com.trajectory.app.model.DebtPayoffResult;
import com.trajectory.app.validation.Validator;
import com.trajectory.app.ui.components.Theme;
import com.trajectory.app.ui.components.UIComponents;

import javafx.geometry.Insets;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Displays a debt payoff graph, summary, and projection status.
 */
public class DebtProjection extends HBox {

    private final NumberAxis xAxis = new NumberAxis();
    private final NumberAxis yAxis = new NumberAxis();

    private final LineChart<Number, Number> chart =
            new LineChart<>(xAxis, yAxis);

    private final TableView<String[]> balanceTable = new TableView<>();

    private final Label payoffDate = new Label("--");
    private final Label payoffDuration = new Label("--");
    private final Label totalInterest = new Label("--");
    private final Label totalPaid = new Label("--");
    private final Label message = new Label();

    /**
     * Creates the debt projection component.
     */
    public DebtProjection() {
        setSpacing(12);

        VBox graphCard = createGraphCard();
        VBox summaryCard = createSummaryCard();

        HBox.setHgrow(graphCard, Priority.ALWAYS);

        getChildren().addAll(graphCard, summaryCard);

        clearProjection();
    }

    // Creates the payoff projection graph
    private VBox createGraphCard() {
        VBox card = UIComponents.createCard();
        card.setPadding(new Insets(14));
        card.setSpacing(6);
        card.setMinWidth(0);

        xAxis.setLabel("Months");
        yAxis.setLabel("Balance ($)");

        xAxis.setForceZeroInRange(true);
        yAxis.setForceZeroInRange(true);

        xAxis.setMinorTickVisible(false);
        yAxis.setMinorTickVisible(false);

        chart.getStyleClass().add("debt-chart");

        chart.getStylesheets().add(
                getClass().getResource("/styles/debt.css")
                        .toExternalForm()
        );

        chart.setCreateSymbols(false);
        chart.setAnimated(false);
        chart.setLegendVisible(false);

        chart.setPrefHeight(250);
        chart.setMinHeight(180);
        chart.setMinWidth(0);

        message.setWrapText(true);

        message.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-text-fill: " + Theme.MUTED + ";"
        );

        card.getChildren().addAll(
                UIComponents.sectionTitle("Payoff Projection"),
                chart,
                UIComponents.sectionTitle("Monthly Balances"),
                createBalanceTable(),
                message
        );

        VBox.setVgrow(chart, Priority.ALWAYS);

        return card;
    }

    // Creates a scrollable table using the same results as the graph.
    private TableView<String[]> createBalanceTable() {
        TableColumn<String[], String> month = new TableColumn<>("Month");
        month.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[0]));

        TableColumn<String[], String> balance =
                new TableColumn<>("Remaining Balance ($)");

        balance.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[1]));

        balanceTable.getColumns().add(month);
        balanceTable.getColumns().add(balance);

        balanceTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        balanceTable.getStyleClass().add("debt-table");

        balanceTable.getStylesheets().add(
                getClass().getResource("/styles/debt.css")
                        .toExternalForm());

        balanceTable.setPrefHeight(150);
        balanceTable.setMinHeight(120);

        balanceTable.setPlaceholder(
                new Label("No projection results"));

        return balanceTable;
    }

    // Creates the pink payoff summary card
    private VBox createSummaryCard() {
        VBox card = UIComponents.createCard();

        card.setPrefWidth(230);
        card.setMinWidth(210);
        card.setMaxWidth(260);

        card.setPadding(new Insets(16));
        card.setSpacing(8);
        card.setMaxHeight(Double.MAX_VALUE);

        card.setStyle(
                "-fx-background-color: " +
                        Theme.DEBT_BG + ";" +
                        "-fx-background-radius: 16;" +
                        "-fx-border-color: " +
                        Theme.DEBT_BORDER + ";" +
                        "-fx-border-radius: 16;"
        );

        Label currentPlan = new Label("CURRENT PLAN");

        currentPlan.setPadding(new Insets(5, 9, 5, 9));

        currentPlan.setStyle(
                "-fx-background-color: " +
                        Theme.SELECTED_PINK + ";" +
                        "-fx-background-radius: 6;" +
                        "-fx-text-fill: " + Theme.DEBT + ";" +
                        "-fx-font-size: 10px;" +
                        "-fx-font-weight: bold;"
        );

        Label disclaimer = UIComponents.descriptionLabel(
                "Estimated projection only. Not financial advice."
        );

        disclaimer.setWrapText(true);
        disclaimer.setMinHeight(Region.USE_PREF_SIZE);

        VBox heading = new VBox(
                8,
                UIComponents.sectionTitle("Payoff Summary"),
                currentPlan
        );

        card.getChildren().addAll(
                heading,
                spacer(),
                createSummaryValue(
                        "Estimated Payoff Date", payoffDate
                ),
                spacer(),
                createSummaryValue(
                        "Estimated Payoff Duration", payoffDuration
                ),
                spacer(),
                createSummaryValue(
                        "Total Interest Paid", totalInterest
                ),
                spacer(),
                createSummaryValue(
                        "Total Amount Paid", totalPaid
                ),
                spacer(),
                disclaimer
        );

        return card;
    }

    // Distributes available vertical space between statistics
    private Region spacer() {
        Region space = new Region();
        VBox.setVgrow(space, Priority.ALWAYS);
        return space;
    }

    // Creates a label and its corresponding financial value
    private VBox createSummaryValue(
            String heading, Label value) {

        Label title = UIComponents.descriptionLabel(heading);
        title.setWrapText(true);
        title.setMinHeight(Region.USE_PREF_SIZE);

        value.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + Theme.DEBT + ";"
        );

        value.setMinHeight(Region.USE_PREF_SIZE);

        VBox section = new VBox(3, title, value);
        section.setMinHeight(Region.USE_PREF_SIZE);

        return section;
    }

    /**
     * Displays the payoff results or the corresponding projection warning.
     * @param debt the debt to display or look up
     * @param result the calculated payoff result
     */
    public void displayProjection(
            Debt debt, DebtPayoffResult result) {

        clearProjection();

        chart.setTitle(debt.getLabel());

        if (result.getPayoffStatus() ==
                DebtPayoffResult.PayoffStatus.PAYMENT_TOO_LOW) {

            message.setText(
                    "The monthly payment must exceed " +
                            "the monthly interest to pay off this debt."
            );

            return;
        }

        if (result.getPayoffStatus() ==
                DebtPayoffResult.PayoffStatus.EXCEEDS_MAXIMUM) {

            message.setText(
                    "The payoff period exceeds " +
                            Validator.MAX_PROJECTION_YEARS +
                            " years."
            );

            return;
        }

        int months = result.getMonthsToPayoff();

        boolean useMonths = months <= 12;

        configureTimeAxis(months, useMonths);

        XYChart.Series<Number, Number> series =
                new XYChart.Series<>();

        series.setName("Current Plan");

        series.getData().add(
                new XYChart.Data<>(0, debt.getBalance())
        );

        ArrayList<Double> balances =
                result.getMonthlyBalance();

        // Displays the remaining balance after each payment
        for (int month = 0; month < balances.size(); month++) {

            balanceTable.getItems().add(new String[]{
                    String.valueOf(month + 1),
                    UIComponents.formatMoney(balances.get(month))
            });

            double time;

            if (useMonths) {
                time = month + 1;
            } else {
                time = (month + 1) / 12.0;
            }

            series.getData().add(
                    new XYChart.Data<>(
                            time, balances.get(month)
                    )
            );
        }

        chart.getData().add(series);

        LocalDate date = LocalDate.now().plusMonths(months);

        payoffDate.setText(
                date.format(
                        DateTimeFormatter.ofPattern("MMM yyyy")
                )
        );

        payoffDuration.setText(
                months + (months == 1 ? " month" : " months")
        );

        totalInterest.setText(
                UIComponents.formatMoney(
                        result.getTotalInterestPaid()
                )
        );

        totalPaid.setText(
                UIComponents.formatMoney(
                        debt.getBalance() +
                                result.getTotalInterestPaid()
                )
        );

        message.setText(
                "Results are estimates and are not financial advice."
        );
    }

    // Adjusts the time axis to the length of the projection
    private void configureTimeAxis(
            int months, boolean useMonths) {

        if (useMonths) {
            xAxis.setLabel("Months");
            xAxis.setAutoRanging(false);
            xAxis.setLowerBound(0);
            xAxis.setUpperBound(Math.max(months, 1));
            xAxis.setTickUnit(months > 6 ? 2 : 1);

        } else {
            xAxis.setLabel("Years");
            xAxis.setAutoRanging(true);
        }
    }

    /**
     * Clears the graph and resets the payoff summary.
     */
    public void clearProjection() {
        chart.getData().clear();
        balanceTable.getItems().clear();
        chart.setTitle("");

        xAxis.setLabel("Months");
        xAxis.setAutoRanging(false);
        xAxis.setLowerBound(0);
        xAxis.setUpperBound(12);
        xAxis.setTickUnit(2);

        payoffDate.setText("--");
        payoffDuration.setText("--");
        totalInterest.setText("--");
        totalPaid.setText("--");

        message.setText(
                "Select a debt to view its payoff projection."
        );
    }
}
