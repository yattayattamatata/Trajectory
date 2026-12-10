
package com.trajectory.app.ui.dashboard;

import com.trajectory.app.model.Investment;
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
 * Displays a summary of investments for the active profile.
 */
public class DashboardInvestment extends VBox {

    private final Button viewButton =
            new Button("Manage Investments  →");

    /**
     * Creates the dashboard investment component.
     * @param user the active user profile
     */
    public DashboardInvestment(User user) {
        double totalInvested = user.getTotalInvested();
        double monthlyContributions = 0;
        int investmentCount = user.getInvestments().size();

        for (Investment investment : user.getInvestments()) {
            monthlyContributions += investment.getMonthlyContribution();
        }

        VBox card = UIComponents.createCard();
        card.setSpacing(6);
        card.setPadding(new Insets(14));

        card.setStyle("-fx-background-color: " + Theme.INVESTMENT_BG + ";" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + Theme.INVESTMENT_BORDER + ";" +
                "-fx-border-radius: 16;");

        Label balance = new Label(
                UIComponents.formatMoney(totalInvested));

        balance.setStyle("-fx-font-size: 26px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + Theme.INVESTMENT + ";");

        VBox balanceSection = new VBox(1,
                UIComponents.descriptionLabel("Current investment balance"),
                balance);

        VBox contributionSection = UIComponents.createStatistic(
                "Monthly contributions",
                UIComponents.formatMoney(monthlyContributions));

        VBox countSection = UIComponents.createStatistic(
                "Investment accounts",
                String.valueOf(investmentCount));

        HBox statistics = new HBox(
                16, contributionSection, countSection);

        HBox.setHgrow(contributionSection, Priority.ALWAYS);
        HBox.setHgrow(countSection, Priority.ALWAYS);

        UIComponents.stylePrimaryButton(
                viewButton, Theme.INVESTMENT);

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
        Label title = UIComponents.sectionTitle("Investment Summary");

        StackPane icon = new StackPane(
                IconUtils.investment(Theme.INVESTMENT, 18));

        icon.setMinSize(26, 26);
        icon.setPrefSize(26, 26);
        icon.setMaxSize(26, 26);

        icon.setStyle("-fx-background-color: #43345F;" +
                "-fx-background-radius: 7;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(8, title, spacer, icon);
        header.setAlignment(Pos.CENTER_LEFT);

        return header;
    }

    /**
     * Sets the action for opening investment management.
     * @param action the callback to execute for this operation
     */
    public void setInvestmentAction(Runnable action) {
        viewButton.setOnAction(e -> action.run());
    }
}
