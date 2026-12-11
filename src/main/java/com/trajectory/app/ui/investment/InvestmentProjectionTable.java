
package com.trajectory.app.ui.investment;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Displays calculated investment growth in a table.
 */
public class InvestmentProjectionTable extends TableView<String[]> {

    private final NumberFormat currency =
            NumberFormat.getCurrencyInstance(Locale.US);

    /**
     * Creates the investment projection results table.
     */
    public InvestmentProjectionTable() {

        TableColumn<String[], String> period =
                new TableColumn<>("Period");

        period.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[0]));

        TableColumn<String[], String> balance =
                new TableColumn<>("Projected Balance ($)");

        balance.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue()[1]));

        getColumns().add(period);
        getColumns().add(balance);

        setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // Keeps the projection table compact.
        setPrefHeight(120);
        setMinHeight(100);

        // Matches the existing investment table styling.
        getStyleClass().add("investment-table");

        setPlaceholder(new Label("No projection results"));
    }

    /**
     * Displays the starting balance and calculated growth.
     *
     * @param startingBalance the original investment balance
     * @param balances the calculated investment balances
     * @param months the total projection duration in months
     * @param useMonths whether the projection uses months
     */
    public void displayResults(double startingBalance,
                               List<Double> balances,
                               int months,
                               boolean useMonths) {

        clearResults();

        getItems().add(new String[]{
                "Starting Balance",
                currency.format(startingBalance)
        });

        for (int i = 0; i < balances.size(); i++) {

            int elapsedMonths = Math.min((i + 1) * 12, months);

            String period;

            if (useMonths || elapsedMonths % 12 != 0) {
                period = "Month " + elapsedMonths;
            } else {
                period = "Year " + (elapsedMonths / 12);
            }

            getItems().add(new String[]{
                    period,
                    currency.format(balances.get(i))
            });
        }
    }

    /**
     * Removes the previous projection results.
     */
    public void clearResults() {
        getItems().clear();
    }
}
