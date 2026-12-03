package com.trajectory.app.ui.components;

import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

public final class IconUtils {

    private IconUtils() {
    }

    // Creates a reusable vector icon.
    public static StackPane createIcon(
            String path, String color, double size) {

        SVGPath icon = new SVGPath();

        icon.setContent(path);
        icon.setFill(Color.TRANSPARENT);
        icon.setStroke(Color.web(color));
        icon.setStrokeWidth(1.7);
        icon.setStrokeLineCap(StrokeLineCap.ROUND);
        icon.setStrokeLineJoin(StrokeLineJoin.ROUND);

        double scale = size / 24.0;

        icon.setScaleX(scale);
        icon.setScaleY(scale);

        StackPane container = new StackPane(icon);

        container.setMinSize(size, size);
        container.setPrefSize(size, size);
        container.setMaxSize(size, size);

        return container;
    }

    // Trajectory branding.
    public static StackPane logo(String color, double size) {

        return createIcon(
                "M3 18 L9 12 L14 16 L21 5 " +
                        "M15 5 H21 V11",
                color, size
        );
    }

    // Dashboard navigation icon.
    public static StackPane dashboard(String color, double size) {

        return createIcon(
                "M3 3 H10 V10 H3 Z " +
                        "M14 3 H21 V10 H14 Z " +
                        "M3 14 H10 V21 H3 Z " +
                        "M14 14 H21 V21 H14 Z",
                color, size
        );
    }

    // Budget navigation icon.
    public static StackPane budget(String color, double size) {

        return createIcon(
                "M4 5 H20 V20 H4 Z " +
                        "M4 9 H20 " +
                        "M14 13 H21 V17 H14 Z",
                color, size
        );
    }

    // Debt navigation icon.
    public static StackPane debt(String color, double size) {

        return createIcon(
                "M3 5 H21 V19 H3 Z " +
                        "M3 9 H21 " +
                        "M6 15 H11",
                color, size
        );
    }

    // Investment navigation icon.
    public static StackPane investment(String color, double size) {

        return createIcon(
                "M3 20 H21 " +
                        "M5 16 V12 " +
                        "M10 16 V8 " +
                        "M15 16 V10 " +
                        "M20 16 V4",
                color, size
        );
    }

    // Switch profile icon.
    public static StackPane switchProfile(
            String color, double size) {

        return createIcon(
                "M3 7 H21 L17 3 " +
                        "M21 7 L17 11 " +
                        "M21 17 H3 L7 13 " +
                        "M3 17 L7 21",
                color, size
        );
    }

    // Edit action icon.
    public static StackPane edit(String color, double size) {

        return createIcon(
                "M4 16 L4 20 L8 20 L21 7 L17 3 Z " +
                        "M14 6 L18 10",
                color, size
        );
    }

    // Delete action icon.
    public static StackPane delete(String color, double size) {

        return createIcon(
                "M3 6 H21 " +
                        "M5 6 L6 21 H18 L19 6 " +
                        "M9 6 V3 H15 V6 " +
                        "M10 10 V17 " +
                        "M14 10 V17",
                color, size
        );
    }

    // Add action icon.
    public static StackPane add(String color, double size) {

        return createIcon(
                "M12 4 V20 M4 12 H20",
                color, size
        );
    }

    // Income icon.
    public static StackPane income(String color, double size) {

        return createIcon(
                "M19 5 L5 19 " +
                        "M5 9 V19 H15",
                color, size
        );
    }

    // Expense icon.
    public static StackPane expense(String color, double size) {

        return createIcon(
                "M5 19 L19 5 " +
                        "M9 5 H19 V15",
                color, size
        );
    }
}