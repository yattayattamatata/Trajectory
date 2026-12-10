
package com.trajectory.app.ui.dashboard;

import com.trajectory.app.model.Debt;
import com.trajectory.app.model.User;
import com.trajectory.app.ui.components.IconUtils;
import com.trajectory.app.ui.components.Theme;
import com.trajectory.app.ui.components.UIComponents;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

/**
 * Displays a summary of debts for the active profile.
 */
public class DashboardDebt extends VBox {

    private final Button viewButton = new Button("Manage Debts  →");

    /**
     * Creates the dashboard debt component.
     * @param user the active user profile
     */
    public DashboardDebt(User user) {
        double totalDebt = user.getTotalDebt();
        double monthlyPayments = 0;
        int activeDebts = 0;

        for (Debt debt : user.getDebts()) {
            if (debt.getBalance() > 0) {
                monthlyPayments += debt.getMinimumPayment();
                activeDebts++;
            }
        }

        VBox card = UIComponents.createCard();
        card.setSpacing(6);
        card.setPadding(new Insets(14));

        card.setStyle("-fx-background-color: " + Theme.DEBT_BG + ";" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + Theme.DEBT_BORDER + ";" +
                "-fx-border-radius: 16;");

        Label balance = new Label(
                UIComponents.formatMoney(totalDebt));

        balance.setStyle("-fx-font-size: 26px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + Theme.DEBT + ";");

        VBox balanceSection = new VBox(1,
                UIComponents.descriptionLabel("Total outstanding debt"),
                balance);

        VBox paymentSection = UIComponents.createStatistic(
                "Monthly payments",
                UIComponents.formatMoney(monthlyPayments));

        VBox countSection = UIComponents.createStatistic(
                "Active debts",
                String.valueOf(activeDebts));

        HBox statistics = new HBox(16, paymentSection, countSection);

        HBox.setHgrow(paymentSection, Priority.ALWAYS);
        HBox.setHgrow(countSection, Priority.ALWAYS);

        UIComponents.stylePrimaryButton(viewButton, Theme.DEBT);

        viewButton.setMaxWidth(Double.MAX_VALUE);
        viewButton.setPrefHeight(30);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll(
                createHeader(),
                balanceSection,
                statistics,
                spacer,
                viewButton);

        getChildren().add(card);
        VBox.setVgrow(card, Priority.ALWAYS);
    }

    private HBox createHeader() {
        Label title = UIComponents.sectionTitle("Debt Summary");

        StackPane icon = new StackPane(
                IconUtils.debt(Theme.DEBT, 18));

        icon.setMinSize(26, 26);
        icon.setPrefSize(26, 26);
        icon.setMaxSize(26, 26);

        icon.setStyle("-fx-background-color: " +
                Theme.SELECTED_PINK + ";" +
                "-fx-background-radius: 7;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(8, title, spacer, icon);
        header.setAlignment(Pos.CENTER_LEFT);

        return header;
    }

    /**
     * Sets the action for opening debt management.
     * @param action the callback to execute for this operation
     */
    public void setDebtAction(Runnable action) {
        viewButton.setOnAction(e -> action.run());
    }
}
