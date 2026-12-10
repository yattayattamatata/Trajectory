
package com.trajectory.app.ui.dashboard;

import com.trajectory.app.model.Budget;
import com.trajectory.app.model.User;
import com.trajectory.app.ui.components.IconUtils;
import com.trajectory.app.ui.components.Theme;
import com.trajectory.app.ui.components.UIComponents;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.time.LocalDate;

/**
 * Displays income, expenses, and remaining funds for the current month.
 */
public class DashboardSummary extends HBox {

    private double income;
    private double expenses;
    private double remaining;

    /**
     * Creates the dashboard summary component.
     * @param user the active user profile
     */
    public DashboardSummary(User user) {
        setSpacing(12);
        setFillHeight(true);

        calculateMonthlyTotals(user);

        VBox budgetCard = createBudgetCard();

        VBox incomeCard = createMoneyCard(
                "Monthly Income", income,
                IconUtils.income(Theme.INCOME, 20),
                Theme.INCOME, "#103D30");

        VBox expenseCard = createMoneyCard(
                "Monthly Expenses", expenses,
                IconUtils.expense(Theme.EXPENSE, 20),
                Theme.EXPENSE, "#58282D");

        VBox moneyCards = new VBox(12, incomeCard, expenseCard);

        budgetCard.setMinWidth(0);
        moneyCards.setMinWidth(0);

        budgetCard.prefWidthProperty().bind(
                widthProperty().subtract(12).multiply(0.62));

        moneyCards.prefWidthProperty().bind(
                widthProperty().subtract(12).multiply(0.38));

        VBox.setVgrow(incomeCard, Priority.ALWAYS);
        VBox.setVgrow(expenseCard, Priority.ALWAYS);

        getChildren().addAll(budgetCard, moneyCards);
    }

    private void calculateMonthlyTotals(User user) {
        LocalDate today = LocalDate.now();

        for (Budget budget : user.getBudgets()) {
            if (budget.getMonth() == today.getMonthValue()
                    && budget.getYear() == today.getYear()) {

                income += budget.calculateTotalIncome();
                expenses += budget.calculateTotalExpense();
                remaining += budget.calculateRemainingBudget();
            }
        }
    }

    private VBox createBudgetCard() {
        VBox card = new VBox(5);

        card.setPadding(new Insets(18));
        card.setPrefHeight(190);

        card.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, "
                        + Theme.GRADIENT_START + ", "
                        + Theme.GRADIENT_MIDDLE + ", "
                        + Theme.GRADIENT_END + ");"
                        + "-fx-background-radius: 16;");

        Label heading = createLabel(
                "Remaining Budget", 15, Theme.WHITE, true);

        Label amount = createLabel(
                UIComponents.formatMoney(remaining),
                38, Theme.WHITE, true);

        Label description = createLabel(
                "Available to spend this month",
                12, "#EAD7F2", false);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(
                heading, amount, description,
                spacer, createBudgetProgress());

        return card;
    }

    private VBox createBudgetProgress() {
        double spentPercent = income > 0
                ? expenses / income * 100 : 0;

        double remainingPercent = income > 0
                ? remaining / income * 100 : 0;

        double progress = Math.max(0,
                Math.min(1, spentPercent / 100));

        Region track = new Region();
        track.setStyle(
                "-fx-background-color: rgba(255,255,255,0.20);"
                        + "-fx-background-radius: 10;");

        Region fill = new Region();
        fill.setStyle(
                "-fx-background-color: white;"
                        + "-fx-background-radius: 10;");

        StackPane progressBar = new StackPane(track, fill);
        progressBar.setAlignment(Pos.CENTER_LEFT);
        progressBar.setMinHeight(7);
        progressBar.setPrefHeight(7);
        progressBar.setMaxHeight(7);

        fill.setMinWidth(0);
        fill.maxWidthProperty().bind(
                progressBar.widthProperty().multiply(progress));

        Label left = createLabel(
                income > 0
                        ? Math.round(remainingPercent) + "% remaining"
                        : "No income recorded",
                12, Theme.WHITE, false);

        Label right = createLabel(
                income > 0
                        ? Math.round(spentPercent) + "% spent"
                        : "",
                12, Theme.WHITE, false);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox labels = new HBox(left, spacer, right);

        return new VBox(6, progressBar, labels);
    }

    private VBox createMoneyCard(String heading, double amount,
                                 Node icon, String color,
                                 String background) {

        VBox card = new VBox(3);

        card.setPadding(new Insets(10, 16, 10, 16));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxHeight(Double.MAX_VALUE);

        card.setStyle("-fx-background-color: " + background + ";"
                + "-fx-background-radius: 16;");

        Label title = createLabel(heading, 13, color, true);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(8, title, spacer, icon);
        header.setAlignment(Pos.CENTER_LEFT);

        Label value = createLabel(
                UIComponents.formatMoney(amount),
                26, color, true);

        card.getChildren().addAll(header, value);

        return card;
    }

    private Label createLabel(String text, int size,
                              String color, boolean bold) {

        Label label = new Label(text);

        label.setStyle("-fx-font-size: " + size + "px;"
                + "-fx-text-fill: " + color + ";"
                + "-fx-font-weight: "
                + (bold ? "bold" : "normal") + ";");

        return label;
    }

    /**
     * Returns the displayed income total.
     * @return the total income
     */
    public double getIncome() {
        return income;
    }

    /**
     * Returns the displayed expense total.
     * @return the total expenses
     */
    public double getExpenses() {
        return expenses;
    }

    /**
     * Returns the displayed remaining funds.
     * @return the remaining funds
     */
    public double getRemaining() {
        return remaining;
    }
}
