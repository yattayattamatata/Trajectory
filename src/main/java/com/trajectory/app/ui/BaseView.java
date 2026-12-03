package com.trajectory.app.ui;

import com.trajectory.app.controller.Controller;
import javafx.scene.layout.BorderPane;

// Common base class for the application views.
public abstract class BaseView extends BorderPane {

    protected final Controller controller;

    public BaseView(Controller controller) {
        this.controller = controller;
    }
}