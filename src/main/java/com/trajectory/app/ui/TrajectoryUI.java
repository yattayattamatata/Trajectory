package com.trajectory.app.ui;

import com.trajectory.app.controller.Controller;
import com.trajectory.app.data.SchemaInitializer;
import com.trajectory.app.ui.components.Sidebar;
import com.trajectory.app.ui.components.Theme;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.net.URL;

public class TrajectoryUI extends Application {

    private BorderPane root;
    private Sidebar sidebar;

    private final Controller controller = new Controller();

    @Override
    public void start(Stage stage) {

        loadFonts();

        root = new BorderPane();

        root.setStyle(
                "-fx-background-color: " + Theme.BG + ";" +
                        "-fx-font-family: '" + Theme.FONT + "';"
        );

        Scene scene = new Scene(root, 1200, 800);

        stage.setTitle("Trajectory");
        stage.setScene(scene);
        stage.setMinWidth(950);
        stage.setMinHeight(600);

        try {

            SchemaInitializer.initialize();

            showProfiles();

            stage.show();

        } catch (RuntimeException e) {

            Alert alert = new Alert(Alert.AlertType.ERROR);

            alert.setTitle("Trajectory");
            alert.setHeaderText("Unable to initialize Trajectory");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    // Loads the custom application fonts.
    private void loadFonts() {

        String[] weights = {
                "Regular",
                "Medium",
                "SemiBold",
                "Bold",
                "ExtraBold"
        };

        for (String weight : weights) {

            URL font = getClass().getResource(
                    "/fonts/static/PlusJakartaSans-" + weight + ".ttf"
            );

            if (font != null) {

                Font.loadFont(font.toExternalForm(), 13);

            } else {

                System.err.println(
                        "Unable to find font: " + weight
                );
            }
        }
    }

    // Displays the profile selection screen.
    private void showProfiles() {

        controller.clearActiveUser();

        ProfileView profileView = new ProfileView(

                controller.getProfiles(),

                user -> {

                    controller.loadUser(user.getDatabaseID());

                    openDashboard();
                },

                name -> {

                    controller.createProfile(name);

                    openDashboard();
                }
        );

        sidebar = null;

        root.setLeft(null);
        root.setCenter(profileView);
    }

    // Creates the sidebar after a profile is selected.
    private void openDashboard() {

        sidebar = new Sidebar(
                controller.getCurrentUser().getName()
        );

        sidebar.setDashboardAction(this::showDashboard);
        sidebar.setBudgetAction(this::showBudget);
        sidebar.setDebtAction(this::showDebt);
        sidebar.setInvestmentAction(this::showInvestments);
        sidebar.setSwitchProfileAction(this::showProfiles);

        root.setLeft(sidebar);

        showDashboard();
    }

    // Displays the dashboard.
    private void showDashboard() {

        sidebar.selectDashboard();

        DashboardView dashboard = new DashboardView(controller);

        dashboard.setBudgetAction(this::showBudget);
        dashboard.setDebtAction(this::showDebt);
        dashboard.setInvestmentAction(this::showInvestments);

        root.setCenter(dashboard);
    }

    // Displays the budget page.
    private void showBudget() {

        sidebar.selectBudget();

        showPlaceholder(
                "Budget Manager",
                "Budget management features will appear here."
        );
    }

    // Displays the debt page.
    private void showDebt() {

        sidebar.selectDebt();

        DebtView debtView = new DebtView(controller);

        root.setCenter(debtView);
    }

    // Displays the investment page.
    private void showInvestments() {

        sidebar.selectInvestment();

        showPlaceholder(
                "Investment Manager",
                "Investment management features will appear here."
        );
    }

    // Displays a temporary page until integration is complete.
    private void showPlaceholder(
            String heading, String description) {

        Label title = new Label(heading);

        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + Theme.TEXT + ";"
        );

        Label subtitle = new Label(description);

        subtitle.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: " + Theme.MUTED + ";"
        );

        VBox content = new VBox(15, title, subtitle);

        content.setPadding(new Insets(25));

        root.setCenter(content);
    }

    public static void main(String[] args) {

        launch(args);
    }
}