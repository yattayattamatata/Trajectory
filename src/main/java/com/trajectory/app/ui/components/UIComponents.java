
package com.trajectory.app.ui.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;

import java.util.Locale;

public final class UIComponents {

    private UIComponents() {
    }

    public static VBox createCard() {
        VBox card = new VBox(10);
        card.setPadding(new Insets(18));
        card.setMinWidth(0);

        card.setStyle("-fx-background-color: " + Theme.CARD + ";" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + Theme.BORDER + ";" +
                "-fx-border-radius: 16;");

        return card;
    }

    public static Label sectionTitle(String text) {
        Label label = new Label(text);

        label.setStyle("-fx-font-size: 17px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + Theme.TEXT + ";");

        return label;
    }

    public static Label fieldLabel(String text) {
        Label label = new Label(text);

        label.setStyle("-fx-font-size: 12px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + Theme.TEXT + ";");

        return label;
    }

    public static Label descriptionLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);

        label.setStyle("-fx-font-size: 12px;" +
                "-fx-text-fill: " + Theme.MUTED + ";");

        return label;
    }

    public static void styleTextField(TextField field) {
        field.setPrefHeight(38);

        field.setStyle("-fx-background-color: " + Theme.INPUT_BG + ";" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: " + Theme.BORDER + ";" +
                "-fx-border-radius: 8;" +
                "-fx-font-size: 13px;" +
                "-fx-text-fill: " + Theme.TEXT + ";" +
                "-fx-prompt-text-fill: " + Theme.MUTED + ";" +
                "-fx-highlight-fill: " + Theme.PRIMARY + ";" +
                "-fx-highlight-text-fill: white;");
    }

    public static void stylePrimaryButton(Button button, String color) {
        button.setPrefHeight(38);

        String textColor = Theme.BG;

        if (color.equals(Theme.PRIMARY) ||
                color.equals(Theme.PRIMARY_HOVER)) {
            textColor = Theme.WHITE;
        }

        button.setStyle("-fx-background-color: " + color + ";" +
                "-fx-text-fill: " + textColor + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;");

        addButtonHover(button);
    }

    public static void stylePinkButton(Button button) {
        stylePrimaryButton(button, Theme.PRIMARY);
    }

    public static void styleSecondaryButton(Button button) {
        button.setPrefHeight(38);

        button.setStyle("-fx-background-color: " + Theme.NEUTRAL_BG + ";" +
                "-fx-text-fill: " + Theme.TEXT + ";" +
                "-fx-border-color: " + Theme.BORDER + ";" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;" +
                "-fx-font-size: 13px;" +
                "-fx-cursor: hand;");

        addButtonHover(button);
    }

    private static void addButtonHover(Button button) {
        button.setOnMouseEntered(e -> button.setOpacity(0.85));
        button.setOnMouseExited(e -> button.setOpacity(1.0));
    }

    public static String formatMoney(double amount) {
        return String.format(Locale.US, "$%,.2f", amount);
    }

    public static HBox createSummaryRow(String name, String amount) {
        Label heading = descriptionLabel(name);
        Label value = new Label(amount);

        value.setStyle("-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + Theme.TEXT + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(10, heading, spacer, value);
        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    public static VBox createBalancePanel(String heading, double amount,
                                          String background, String color) {
        VBox panel = new VBox(5);
        panel.setPadding(new Insets(14));

        panel.setStyle("-fx-background-color: " + background + ";" +
                "-fx-background-radius: 12;");

        Label title = new Label(heading);
        title.setStyle("-fx-font-size: 12px;" +
                "-fx-text-fill: " + color + ";");

        Label value = new Label(formatMoney(amount));
        value.setStyle("-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + color + ";");

        panel.getChildren().addAll(title, value);

        return panel;
    }

    // Creates a reusable statistic with a fixed value.
    public static VBox createStatistic(String heading, String amount) {
        return createStatistic(heading, new Label(amount), 14, 2);
    }

    // Supports statistics whose values need to update.
    public static VBox createStatistic(String heading, Label value,
                                       int fontSize, double spacing) {
        value.setStyle("-fx-font-size: " + fontSize + "px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + Theme.TEXT + ";");

        VBox statistic = new VBox(
                spacing, descriptionLabel(heading), value);

        statistic.setMaxWidth(Double.MAX_VALUE);

        return statistic;
    }
}
