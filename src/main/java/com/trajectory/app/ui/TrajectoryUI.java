package com.trajectory.app.ui;

import com.trajectory.app.model.User;

import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;


public class TrajectoryUI extends Application {

    private BorderPane root;

    // Opening Budget page for the chosen profile during the current session
    private final BudgetWorkspace budgetWorkspace = new BudgetWorkspace();

    private Button dashboardButton;
    private Button budgetButton;
    private Button debtButton;
    private Button investmentsButton;
    private InvestmentView investmentView;

    private static final String DARK = "#252932";
    private static final String PINK = "#AE5276";

    @Override
    public void start(Stage stage) {

        root = new BorderPane();
        root.setStyle("-fx-background-color: #F8F9FB;");

        // Create navigation sidebar
        VBox sidebar = createSidebar();
        root.setLeft(sidebar);

        // Open dashboard when application starts
        showDashboard();

        Scene scene = new Scene(root, 1050, 650);

        stage.setTitle("Trajectory - Personal Finance Manager");
        stage.setScene(scene);

        stage.setMinWidth(950);
        stage.setMinHeight(600);

        stage.show();
    }

    private VBox createSidebar() {

        Label logo = new Label("▥  Trajectory");
        logo.setStyle(
                "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        dashboardButton = createNavButton("⌂  Dashboard");
        budgetButton = createNavButton("▤  Budget");
        debtButton = createNavButton("▣  Debt");
        investmentsButton = createNavButton("▥  Investments");

        dashboardButton.setOnAction(e -> showDashboard());
        budgetButton.setOnAction(e -> showBudget());
        debtButton.setOnAction(e -> showDebt());
        investmentsButton.setOnAction(e -> showInvestments());

        VBox navigation = new VBox(
                10,
                dashboardButton,
                budgetButton,
                debtButton,
                investmentsButton
        );

        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button settingsButton = createNavButton("⚙  Settings");
        Button helpButton = createNavButton("?  Help");

        VBox sidebar = new VBox(
                25,
                logo,
                navigation,
                spacer,
                settingsButton,
                helpButton
        );

        sidebar.setPadding(new Insets(25, 12, 20, 12));
        sidebar.setPrefWidth(190);

        sidebar.setStyle(
                "-fx-background-color: " + DARK + ";"
        );

        return sidebar;
    }

    private Button createNavButton(String text) {

        Button button = new Button(text);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPrefHeight(42);

        button.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #E4E4E8;" +
                        "-fx-font-size: 13px;" +
                        "-fx-background-radius: 6;"
        );

        return button;
    }

    private void selectButton(Button selected) {

        Button[] buttons = {
                dashboardButton,
                budgetButton,
                debtButton,
                investmentsButton
        };

        for (Button button : buttons) {

            if (button == selected) {

                button.setStyle(
                        "-fx-background-color: " + PINK + ";" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 13px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 6;"
                );

            } else {

                button.setStyle(
                        "-fx-background-color: transparent;" +
                                "-fx-text-fill: #E4E4E8;" +
                                "-fx-font-size: 13px;" +
                                "-fx-background-radius: 6;"
                );
            }
        }
    }

    private void showDashboard() {

        selectButton(dashboardButton);

        Label title = new Label("Dashboard");
        title.setStyle(
                "-fx-font-size: 26px;" +
                        "-fx-font-weight: bold;"
        );

        Label welcome = new Label(
                "Welcome to Trajectory!"
        );

        welcome.setStyle("-fx-font-size: 16px;");

        VBox content = new VBox(15, title, welcome);
        content.setPadding(new Insets(25));

        root.setCenter(content);
    }

    /**
     * Opens Budget with the selected profile's saved budgets.
     */
    private void showBudget() {
        BudgetPage page = budgetWorkspace.open();
        if (page != null) {
            selectButton(budgetButton);
            root.setCenter(page);
        }
    }

    private void showDebt() {

        selectButton(debtButton);

        DebtView debtView = new DebtView();

        debtView.setDashboardAction(() -> showDashboard());

        root.setCenter(debtView);
    }

    /**
     * Opens Investments for the profile used by the desktop app.
     */
    private void showInvestments() {
        try {
            if (investmentView == null) {
                User user = budgetWorkspace.getOrChooseProfile();
                if (user == null) {
                    return;
                }
                investmentView = new InvestmentView(user.getDatabaseID(), this::showDashboard);
            }

            selectButton(investmentsButton);
            root.setCenter(investmentView);
        } catch (RuntimeException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Could not open Investments");
            alert.setContentText("Check that Trajectory can access its local database and try again.");
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
