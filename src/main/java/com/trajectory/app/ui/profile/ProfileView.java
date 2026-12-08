package com.trajectory.app.ui.profile;

import com.trajectory.app.model.User;
import com.trajectory.app.ui.components.IconUtils;
import com.trajectory.app.ui.components.Theme;
import com.trajectory.app.ui.components.UIComponents;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

import java.util.List;
import java.util.function.Consumer;

public class ProfileView extends VBox {

    private final ComboBox<User> profiles = new ComboBox<>();
    private final TextField nameField = new TextField();

    private final Button loadButton = new Button("Continue");
    private final Button createButton = new Button("Create Profile");

    private final Label message = new Label();

    public ProfileView(
            List<User> users,
            Consumer<User> loadAction,
            Consumer<String> createAction) {

        setPadding(new Insets(24));

        setStyle(
                "-fx-background-color: " + Theme.BG + ";"
        );

        configureProfiles(users);

        VBox welcomePanel = createWelcomePanel();
        VBox profilePanel = createProfilePanel();

        welcomePanel.prefWidthProperty().bind(
                widthProperty().subtract(48).multiply(0.48)
        );

        profilePanel.prefWidthProperty().bind(
                widthProperty().subtract(48).multiply(0.52)
        );

        HBox layout = new HBox(welcomePanel, profilePanel);

        VBox.setVgrow(layout, Priority.ALWAYS);

        getChildren().add(layout);

        loadButton.setOnAction(e -> loadProfile(loadAction));
        createButton.setOnAction(e -> createProfile(createAction));
        nameField.setOnAction(e -> createProfile(createAction));
    }

    // Creates the gradient welcome panel.
    private VBox createWelcomePanel() {

        VBox panel = new VBox(20);

        panel.setPadding(new Insets(36));
        panel.setMinWidth(0);

        panel.setStyle(
                "-fx-background-color: linear-gradient(" +
                        "to bottom right, " +
                        Theme.GRADIENT_START + ", " +
                        Theme.GRADIENT_MIDDLE + ", " +
                        Theme.GRADIENT_END + ");" +
                        "-fx-background-radius: 20 0 0 20;"
        );

        Label brand = new Label("Trajectory");

        brand.setStyle(
                "-fx-font-size: 25px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        HBox branding = new HBox(
                12,
                IconUtils.logo(Theme.WHITE, 32),
                brand
        );

        branding.setAlignment(Pos.CENTER_LEFT);

        Label heading = new Label(
                "Your money.\nYour future."
        );

        heading.setStyle(
                "-fx-font-size: 42px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        heading.setWrapText(true);

        Label description = new Label(
                "Take control of your finances and build " +
                        "a clearer path toward your financial goals."
        );

        description.setStyle(
                "-fx-font-size: 15px;" +
                        "-fx-text-fill: #EAD7F2;"
        );

        description.setWrapText(true);
        description.setMaxWidth(350);

        VBox introduction = new VBox(
                16, heading, description
        );

        Region topSpace = new Region();
        Region bottomSpace = new Region();

        VBox.setVgrow(topSpace, Priority.ALWAYS);
        VBox.setVgrow(bottomSpace, Priority.ALWAYS);

        Label footer = new Label(
                "Budget. Manage debt. Invest."
        );

        footer.setWrapText(true);

        footer.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-text-fill: #EAD7F2;"
        );

        panel.getChildren().addAll(
                branding,
                topSpace,
                introduction,
                createGrowthGraphic(),
                bottomSpace,
                footer
        );

        return panel;
    }

    // Creates a decorative financial growth graphic.
    private Pane createGrowthGraphic() {

        Pane graphic = new Pane();

        graphic.setPrefSize(300, 170);
        graphic.setMinSize(300, 170);
        graphic.setMaxSize(300, 170);

        // Adds subtle horizontal grid lines.
        for (int y = 20; y <= 140; y += 30) {

            Line gridLine = new Line(10, y, 290, y);

            gridLine.setStroke(
                    Color.web("#FFFFFF", 0.12)
            );

            gridLine.getStrokeDashArray().addAll(
                    4.0, 6.0
            );

            graphic.getChildren().add(gridLine);
        }

        // Adds shading beneath the trend line.
        SVGPath area = new SVGPath();

        area.setContent(
                "M10 135 L55 110 L100 120 " +
                        "L145 75 L190 85 L235 35 " +
                        "L290 15 L290 155 L10 155 Z"
        );

        area.setFill(Color.web("#FFFFFF", 0.08));
        area.setStroke(Color.TRANSPARENT);

        SVGPath trend = new SVGPath();

        trend.setContent(
                "M10 135 L55 110 L100 120 " +
                        "L145 75 L190 85 L235 35 L290 15"
        );

        trend.setFill(Color.TRANSPARENT);
        trend.setStroke(Color.web("#F5D8F5"));
        trend.setStrokeWidth(3);
        trend.setStrokeLineCap(StrokeLineCap.ROUND);
        trend.setStrokeLineJoin(StrokeLineJoin.ROUND);

        graphic.getChildren().addAll(area, trend);

        // Highlights points along the trend.
        double[][] points = {
                {10, 135},
                {55, 110},
                {100, 120},
                {145, 75},
                {190, 85},
                {235, 35},
                {290, 15}
        };

        for (double[] point : points) {

            Circle dot = new Circle(
                    point[0], point[1], 3
            );

            dot.setFill(Color.web("#F5D8F5"));

            graphic.getChildren().add(dot);
        }

        return graphic;
    }

    // Creates the profile selection and creation panel.
    private VBox createProfilePanel() {

        VBox panel = new VBox();

        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(36));
        panel.setMinWidth(0);

        panel.setStyle(
                "-fx-background-color: " + Theme.CARD + ";" +
                        "-fx-background-radius: 0 20 20 0;" +
                        "-fx-border-color: " + Theme.BORDER + ";" +
                        "-fx-border-radius: 0 20 20 0;"
        );

        Label heading = new Label("Welcome to Trajectory");

        heading.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + Theme.TEXT + ";"
        );

        heading.setWrapText(true);

        Label description = UIComponents.descriptionLabel(
                "Select your profile or create one to get started."
        );

        VBox header = new VBox(8, heading, description);

        nameField.setPromptText("Enter your name");

        UIComponents.styleTextField(nameField);
        UIComponents.stylePinkButton(loadButton);
        UIComponents.styleSecondaryButton(createButton);

        profiles.setMaxWidth(Double.MAX_VALUE);

        loadButton.setMaxWidth(Double.MAX_VALUE);
        createButton.setMaxWidth(Double.MAX_VALUE);

        loadButton.setPrefHeight(42);
        createButton.setPrefHeight(42);

        VBox existingProfile = new VBox(
                10,
                UIComponents.fieldLabel("Existing Profile"),
                profiles,
                loadButton
        );

        VBox newProfile = new VBox(
                10,
                UIComponents.fieldLabel("Create a New Profile"),
                nameField,
                createButton
        );

        message.setWrapText(true);

        message.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + Theme.WARNING + ";"
        );

        message.setVisible(false);
        message.setManaged(false);

        VBox content = new VBox(
                24,
                header,
                existingProfile,
                createDivider(),
                newProfile,
                message
        );

        content.setMaxWidth(380);

        panel.getChildren().add(content);

        return panel;
    }

    // Creates the divider between the profile options.
    private HBox createDivider() {

        Region left = new Region();
        Region right = new Region();

        for (Region line : new Region[]{left, right}) {

            line.setPrefHeight(1);
            line.setMaxHeight(1);

            line.setStyle(
                    "-fx-background-color: " + Theme.BORDER + ";"
            );

            HBox.setHgrow(line, Priority.ALWAYS);
        }

        Label label = UIComponents.descriptionLabel("New here?");

        HBox divider = new HBox(12, left, label, right);

        divider.setAlignment(Pos.CENTER);

        return divider;
    }

    // Configures the saved profile dropdown.
    private void configureProfiles(List<User> users) {

        profiles.getItems().setAll(users);

        profiles.setPromptText("Select a profile");
        profiles.setPrefHeight(42);

        profiles.setStyle(
                "-fx-background-color: " + Theme.INPUT_BG + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: " + Theme.BORDER + ";" +
                        "-fx-border-radius: 8;" +
                        "-fx-font-size: 13px;"
        );

        profiles.setCellFactory(list -> createProfileCell());
        profiles.setButtonCell(createProfileCell());

        loadButton.disableProperty().bind(
                profiles.valueProperty().isNull()
        );
    }

    // Displays the profile name in the dropdown.
    private ListCell<User> createProfileCell() {

        return new ListCell<User>() {

            @Override
            protected void updateItem(User user, boolean empty) {

                super.updateItem(user, empty);

                if (empty || user == null) {

                    setText(null);

                } else {

                    setText(
                            user.getName() +
                                    " (ID: " + user.getDatabaseID() + ")"
                    );
                }

                setStyle(
                        "-fx-background-color: " + Theme.INPUT_BG + ";" +
                                "-fx-text-fill: " + Theme.TEXT + ";"
                );
            }
        };
    }

    // Loads the selected saved profile.
    private void loadProfile(Consumer<User> loadAction) {

        try {

            User selected = profiles.getValue();

            if (selected == null) {
                showMessage("Please select a profile.");
                return;
            }

            loadAction.accept(selected);

        } catch (RuntimeException e) {

            showMessage(e.getMessage());
        }
    }

    // Creates a new user profile.
    private void createProfile(Consumer<String> createAction) {

        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            showMessage("Please enter your name.");
            return;
        }

        try {

            createAction.accept(name);

        } catch (RuntimeException e) {

            showMessage(e.getMessage());
        }
    }

    private void showMessage(String text) {

        message.setText(text);
        message.setVisible(true);
        message.setManaged(true);
    }
}