package com.trajectory.app.ui.dashboard;

import com.trajectory.app.model.Budget;
import com.trajectory.app.model.BudgetCategory;
import com.trajectory.app.model.BudgetEntry;
import com.trajectory.app.model.User;
import com.trajectory.app.ui.components.Theme;
import com.trajectory.app.ui.components.UIComponents;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Displays the active profile’s budget overview and spending chart.
 */
public class DashboardBudget extends VBox {

    private final Button viewButton =
            new Button("Manage Budget  →");

    private final String[] chartColors = {
            Theme.CHART_TEAL,
            Theme.CHART_PINK,
            Theme.CHART_ORANGE,
            Theme.CHART_PURPLE,
            Theme.CHART_GREEN,
            Theme.CHART_BLUE,
            Theme.CHART_CYAN,
            Theme.CHART_GOLD
    };

    /**
     * Creates the dashboard budget component.
     * @param user the active user profile
     * @param summary the dashboard summary containing budget totals
     */
    public DashboardBudget(User user, DashboardSummary summary) {
        VBox card = UIComponents.createCard();
        card.setPadding(new Insets(16));
        card.setSpacing(12);

        Map<BudgetCategory, Double> expenses =
                getCategoryExpenses(user);

        HBox chartContent = createBudgetChart(expenses, summary);

        VBox.setVgrow(chartContent, Priority.ALWAYS);

        UIComponents.stylePrimaryButton(
                viewButton, Theme.BUDGET
        );

        viewButton.setMaxWidth(Double.MAX_VALUE);
        viewButton.setPrefHeight(30);

        card.getChildren().addAll(
                createHeader(),
                chartContent,
                viewButton
        );

        getChildren().add(card);
        VBox.setVgrow(card, Priority.ALWAYS);
    }

    // Creates the card heading
    private HBox createHeader() {
        Label title = UIComponents.sectionTitle(
                "Spending Breakdown"
        );

        Label month = new Label("This Month");
        month.setPadding(new Insets(5, 10, 5, 10));

        month.setStyle(
                "-fx-background-color: " + Theme.BUDGET_BG + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-text-fill: " + Theme.BUDGET + ";" +
                        "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(8, title, spacer, month);
        header.setAlignment(Pos.CENTER_LEFT);

        return header;
    }

    // Groups current monthly expenses by category
    private Map<BudgetCategory, Double> getCategoryExpenses(
            User user) {

        Map<BudgetCategory, Double> expenses =
                new LinkedHashMap<>();

        LocalDate today = LocalDate.now();

        for (Budget budget : user.getBudgets()) {
            if (budget.getMonth() == today.getMonthValue()
                    && budget.getYear() == today.getYear()) {

                for (BudgetEntry entry : budget.getEntries()) {
                    if (entry.getCategoryType()
                            == BudgetCategory.Type.EXPENSE
                            && entry.getAmount() > 0) {

                        BudgetCategory category =
                                entry.getBudgetCategory();

                        double total = expenses.getOrDefault(
                                category, 0.0
                        );

                        expenses.put(
                                category, total + entry.getAmount()
                        );
                    }
                }
            }
        }

        return expenses;
    }

    // Builds the spending chart and legend
    private HBox createBudgetChart(
            Map<BudgetCategory, Double> expenses,
            DashboardSummary summary) {

        PieChart chart = new PieChart();

        chart.setLegendVisible(false);
        chart.setLabelsVisible(false);
        chart.setAnimated(false);

        chart.setPrefSize(250, 250);
        chart.setMinSize(180, 180);
        chart.setMaxSize(250, 250);

        chart.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-padding: 0;"
        );

        VBox legend = new VBox(10);
        legend.setAlignment(Pos.CENTER_LEFT);
        legend.setPadding(new Insets(8));

        if (expenses.isEmpty()) {
            addSlice(chart, "No Expenses", 1, Theme.BORDER);

            Label emptyTitle = UIComponents.sectionTitle(
                    "No expenses recorded"
            );

            Label message = UIComponents.descriptionLabel(
                    "Add expenses in the Budget page to see " +
                            "your spending breakdown."
            );

            legend.getChildren().addAll(
                    emptyTitle, message
            );

        } else {
            int index = 0;

            for (Map.Entry<BudgetCategory, Double> entry
                    : expenses.entrySet()) {

                String category = entry.getKey().toString();
                double amount = entry.getValue();

                String color = chartColors[
                        index % chartColors.length
                        ];

                double percent = 0;

                if (summary.getExpenses() > 0) {
                    percent = amount / summary.getExpenses() * 100;
                }

                addSlice(chart, category, amount, color);

                legend.getChildren().add(
                        createLegendRow(
                                category, amount, percent, color
                        )
                );

                index++;
            }
        }

        StackPane doughnut = createDoughnut(
                chart, summary.getExpenses()
        );

        ScrollPane legendScroll = new ScrollPane(legend);

        legendScroll.setFitToWidth(true);
        legendScroll.setFitToHeight(true);
        legendScroll.setPrefHeight(230);
        legendScroll.setMinHeight(0);

        legendScroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        legendScroll.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        legendScroll.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-background: " + Theme.CARD + ";" +
                        "-fx-border-color: transparent;" +
                        "-fx-padding: 0;"
        );

        HBox content = new HBox(20, doughnut, legendScroll);
        content.setAlignment(Pos.CENTER);
        content.setMinHeight(180);

        HBox.setHgrow(legendScroll, Priority.ALWAYS);

        return content;
    }

    // Adds a colored section to the chart
    private void addSlice(
            PieChart chart, String name,
            double amount, String color) {

        PieChart.Data slice = new PieChart.Data(name, amount);

        String style =
                "-fx-pie-color: " + color + ";" +
                        "-fx-border-color: " + Theme.CARD + ";" +
                        "-fx-border-width: 1;";

        slice.nodeProperty().addListener(
                (observable, oldNode, newNode) -> {
                    if (newNode != null) {
                        newNode.setStyle(style);
                    }
                }
        );

        chart.getData().add(slice);

        if (slice.getNode() != null) {
            slice.getNode().setStyle(style);
        }
    }

    // Creates a spending category legend entry
    private VBox createLegendRow(
            String category, double amount,
            double percent, String color) {

        Circle marker = new Circle(5, Color.web(color));

        Label name = UIComponents.descriptionLabel(category);

        name.setStyle(
                "-fx-text-fill: " + Theme.TEXT + ";" +
                        "-fx-font-size: 12px;"
        );

        Label percentage = UIComponents.descriptionLabel(
                Math.round(percent) + "%"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox heading = new HBox(
                8, marker, name, spacer, percentage
        );

        heading.setAlignment(Pos.CENTER_LEFT);

        Label value = new Label(
                UIComponents.formatMoney(amount)
        );

        value.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + Theme.TEXT + ";"
        );

        value.setPadding(new Insets(0, 0, 0, 18));

        return new VBox(3, heading, value);
    }

    // Displays total spending inside the donut
    private StackPane createDoughnut(
            PieChart chart, double expenses) {

        Circle center = new Circle(
                70, Color.web(Theme.CARD)
        );

        center.radiusProperty().bind(
                javafx.beans.binding.Bindings.min(
                        chart.widthProperty(),
                        chart.heightProperty()
                ).multiply(0.29)
        );

        Label amount = new Label(
                UIComponents.formatMoney(expenses)
        );

        amount.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + Theme.TEXT + ";"
        );

        Label description = UIComponents.descriptionLabel(
                "Total spent"
        );

        VBox centerText = new VBox(3, amount, description);
        centerText.setAlignment(Pos.CENTER);

        center.setMouseTransparent(true);
        centerText.setMouseTransparent(true);

        StackPane doughnut = new StackPane(
                chart, center, centerText
        );

        doughnut.setPrefSize(250, 250);
        doughnut.setMinSize(180, 180);
        doughnut.setMaxSize(250, 250);

        return doughnut;
    }

    /**
     * Sets the action for opening budget management.
     * @param action the callback to execute for this operation
     */
    public void setBudgetAction(Runnable action) {
        viewButton.setOnAction(e -> action.run());
    }
}