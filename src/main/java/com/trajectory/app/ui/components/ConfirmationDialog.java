
package com.trajectory.app.ui.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public final class ConfirmationDialog {

    private ConfirmationDialog() {
    }

    // Displays a reusable confirmation dialog for deletion.
    public static boolean confirmDelete(
            Node owner, String title, String name) {

        Stage dialog = new Stage();

        dialog.initOwner(owner.getScene().getWindow());
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.initStyle(StageStyle.TRANSPARENT);
        dialog.setTitle(title);
        dialog.setResizable(false);

        boolean[] confirmed = {false};

        Label heading = UIComponents.sectionTitle(title);

        HBox header = new HBox(
                10,
                IconUtils.delete(Theme.WARNING, 22),
                heading
        );

        header.setAlignment(Pos.CENTER_LEFT);

        Label message = new Label(
                "Are you sure you want to delete " + name + "?");

        message.setWrapText(true);
        message.setStyle("-fx-font-size: 14px;" +
                "-fx-text-fill: " + Theme.TEXT + ";");

        Label description = UIComponents.descriptionLabel(
                "This action cannot be undone.");

        Button cancel = new Button("Cancel");
        Button delete = new Button("Delete");

        UIComponents.styleSecondaryButton(cancel);
        UIComponents.stylePrimaryButton(delete, Theme.WARNING);

        cancel.setPrefWidth(100);
        delete.setPrefWidth(100);

        cancel.setCancelButton(true);

        cancel.setOnAction(event -> dialog.close());

        delete.setOnAction(event -> {
            confirmed[0] = true;
            dialog.close();
        });

        HBox buttons = new HBox(10, cancel, delete);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox card = UIComponents.createCard();
        card.setPadding(new Insets(22));
        card.setSpacing(16);
        card.setPrefWidth(380);

        card.getChildren().addAll(
                header,
                message,
                description,
                buttons
        );

        Scene scene = new Scene(card);
        scene.setFill(Color.TRANSPARENT);

        card.setStyle(card.getStyle() +
                "-fx-font-family: " + Theme.FONT + ";");

        dialog.setScene(scene);

        dialog.setOnShown(event -> cancel.requestFocus());

        dialog.showAndWait();

        return confirmed[0];
    }
}
