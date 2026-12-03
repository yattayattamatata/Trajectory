package com.trajectory.app.ui.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class Sidebar extends VBox {

    private final Button dashboardButton = new Button("Dashboard");
    private final Button budgetButton = new Button("Budget");
    private final Button debtButton = new Button("Debt");
    private final Button investmentButton = new Button("Investments");
    private final Button switchButton = new Button("Switch Profile");

    public Sidebar(String userName) {

        setSpacing(28);
        setPadding(new Insets(24, 14, 20, 14));

        setPrefWidth(210);
        setMinWidth(210);
        setMaxWidth(210);

        setStyle(
                "-fx-background-color: " + Theme.SIDEBAR + ";" +
                        "-fx-border-color: transparent " +
                        Theme.BORDER + " transparent transparent;"
        );

        VBox navigation = createNavigation();

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        getChildren().addAll(
                createBranding(),
                navigation,
                spacer,
                createProfileSection(userName)
        );

        selectDashboard();
    }

    // Creates the Trajectory branding.
    private HBox createBranding() {

        Node logoIcon = IconUtils.logo(Theme.DEBT, 28);

        Label logo = new Label("Trajectory");

        logo.setStyle(
                "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + Theme.TEXT + ";"
        );

        HBox branding = new HBox(10, logoIcon, logo);
        branding.setAlignment(Pos.CENTER_LEFT);

        return branding;
    }

    // Creates the main navigation section.
    private VBox createNavigation() {

        Label workspace = new Label("WORKSPACE");

        workspace.setStyle(
                "-fx-font-size: 10px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + Theme.MUTED + ";"
        );

        configureButton(dashboardButton);
        configureButton(budgetButton);
        configureButton(debtButton);
        configureButton(investmentButton);

        return new VBox(
                8,
                workspace,
                dashboardButton,
                budgetButton,
                debtButton,
                investmentButton
        );
    }

    // Displays the active user profile.
    private VBox createProfileSection(String name) {

        String initial = name.isEmpty()
                ? "?"
                : name.substring(0, 1).toUpperCase();

        Label avatar = new Label(initial);

        avatar.setMinSize(38, 38);
        avatar.setAlignment(Pos.CENTER);

        avatar.setStyle(
                "-fx-background-color: " + Theme.DEBT_BG + ";" +
                        "-fx-background-radius: 12;" +
                        "-fx-text-fill: " + Theme.DEBT + ";" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;"
        );

        Label activeUser = new Label(name);
        activeUser.setWrapText(true);

        activeUser.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + Theme.TEXT + ";"
        );

        Label profileLabel = new Label("Active Profile");

        profileLabel.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-text-fill: " + Theme.MUTED + ";"
        );

        VBox details = new VBox(3, activeUser, profileLabel);

        HBox profile = new HBox(10, avatar, details);
        profile.setAlignment(Pos.CENTER_LEFT);

        configureButton(switchButton);

        styleButton(
                switchButton, false, Theme.MUTED,
                IconUtils.switchProfile(Theme.MUTED, 18)
        );

        Region divider = new Region();

        divider.setPrefHeight(1);
        divider.setMaxHeight(1);

        divider.setStyle(
                "-fx-background-color: " + Theme.BORDER + ";"
        );

        return new VBox(
                12, divider, profile, switchButton
        );
    }

    // Configures the shared navigation button properties.
    private void configureButton(Button button) {

        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPrefHeight(44);
        button.setGraphicTextGap(12);

        button.setPadding(new Insets(10, 12, 10, 12));

        button.setOnMouseEntered(e -> button.setOpacity(0.85));
        button.setOnMouseExited(e -> button.setOpacity(1.0));
    }

    // Applies the selected or unselected button appearance.
    private void styleButton(
            Button button, boolean selected,
            String color, Node icon) {

        String background = selected
                ? Theme.PRIMARY
                : "transparent";

        String textColor = selected
                ? Theme.WHITE
                : color;

        button.setGraphic(icon);

        button.setStyle(
                "-fx-background-color: " + background + ";" +
                        "-fx-text-fill: " + textColor + ";" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
        );
    }

    // Updates the selected navigation item.
    private void selectButton(Button selected) {

        styleButton(
                dashboardButton,
                selected == dashboardButton,
                Theme.TEXT,
                IconUtils.dashboard(
                        selected == dashboardButton
                                ? Theme.WHITE : Theme.TEXT, 18)
        );

        styleButton(
                budgetButton,
                selected == budgetButton,
                Theme.BUDGET,
                IconUtils.budget(
                        selected == budgetButton
                                ? Theme.WHITE : Theme.BUDGET, 18)
        );

        styleButton(
                debtButton,
                selected == debtButton,
                Theme.DEBT,
                IconUtils.debt(
                        selected == debtButton
                                ? Theme.WHITE : Theme.DEBT, 18)
        );

        styleButton(
                investmentButton,
                selected == investmentButton,
                Theme.INVESTMENT,
                IconUtils.investment(
                        selected == investmentButton
                                ? Theme.WHITE : Theme.INVESTMENT, 18)
        );
    }

    public void selectDashboard() {
        selectButton(dashboardButton);
    }

    public void selectBudget() {
        selectButton(budgetButton);
    }

    public void selectDebt() {
        selectButton(debtButton);
    }

    public void selectInvestment() {
        selectButton(investmentButton);
    }

    // Connects navigation buttons to the application.
    public void setDashboardAction(Runnable action) {
        dashboardButton.setOnAction(e -> action.run());
    }

    public void setBudgetAction(Runnable action) {
        budgetButton.setOnAction(e -> action.run());
    }

    public void setDebtAction(Runnable action) {
        debtButton.setOnAction(e -> action.run());
    }

    public void setInvestmentAction(Runnable action) {
        investmentButton.setOnAction(e -> action.run());
    }

    public void setSwitchProfileAction(Runnable action) {
        switchButton.setOnAction(e -> action.run());
    }
}