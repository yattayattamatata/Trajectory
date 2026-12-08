
package com.trajectory.app.ui.debt;

import com.trajectory.app.controller.Controller;
import com.trajectory.app.model.Debt;
import com.trajectory.app.model.DebtPayoffResult;
import com.trajectory.app.validation.Validator;
import com.trajectory.app.ui.components.IconUtils;
import com.trajectory.app.ui.components.Theme;
import com.trajectory.app.ui.components.UIComponents;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;

public class DebtTable extends VBox {

    private final Controller controller;
    private final TableView<Debt> table = new TableView<>();

    private final HashMap<Debt, SimpleStringProperty> payoffDates =
            new HashMap<>();

    private final HashMap<Debt, DebtPayoffResult> projections =
            new HashMap<>();

    private Consumer<Debt> editAction;
    private Consumer<Debt> deleteAction;
    private Consumer<Debt> projectionAction;

    public DebtTable(Controller controller) {
        this.controller = controller;

        configureTable();

        getChildren().add(table);
        VBox.setVgrow(table, Priority.ALWAYS);
    }

    private void configureTable() {
        table.getStyleClass().add("debt-table");

        URL stylesheet = getClass().getResource("/styles/debt.css");

        if (stylesheet != null) {
            table.getStylesheets().add(stylesheet.toExternalForm());
        }

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY);

        table.setFixedCellSize(38);
        table.setPrefHeight(210);
        table.setMinHeight(140);

        TableColumn<Debt, String> name = new TableColumn<>("Debt Name");
        name.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getLabel()));

        TableColumn<Debt, String> balance = new TableColumn<>("Balance");
        balance.setCellValueFactory(data ->
                new SimpleStringProperty(UIComponents.formatMoney(
                        data.getValue().getBalance())));

        TableColumn<Debt, String> apr = new TableColumn<>("APR");
        apr.setCellValueFactory(data ->
                new SimpleStringProperty(String.format("%.2f%%",
                        data.getValue().getAPRDecimal() * 100)));

        TableColumn<Debt, String> payment = new TableColumn<>("Monthly");
        payment.setCellValueFactory(data ->
                new SimpleStringProperty(UIComponents.formatMoney(
                        data.getValue().getMinimumPayment())));

        TableColumn<Debt, String> payoff = new TableColumn<>("Payoff Date");
        payoff.setCellValueFactory(data ->
                payoffDates.get(data.getValue()));

        table.getColumns().addAll(
                name, balance, apr, payment,
                payoff, createActionsColumn());
    }

    private TableColumn<Debt, Void> createActionsColumn() {
        TableColumn<Debt, Void> column = new TableColumn<>("Actions");
        column.setSortable(false);

        column.setCellFactory(col -> new TableCell<Debt, Void>() {

            private final Button edit = createIconButton(
                    IconUtils.edit(Theme.DEBT, 18),
                    "Edit debt", "debt-edit-button");

            private final Button delete = createIconButton(
                    IconUtils.delete(Theme.WARNING, 18),
                    "Delete debt", "debt-delete-button");

            private final HBox actions = new HBox(8, edit, delete);

            {
                actions.setAlignment(Pos.CENTER);

                edit.setOnAction(e -> {
                    Debt debt = getTableRow().getItem();

                    if (debt != null && editAction != null) {
                        editAction.accept(debt);
                    }
                });

                delete.setOnAction(e -> {
                    Debt debt = getTableRow().getItem();

                    if (debt != null && deleteAction != null) {
                        deleteAction.accept(debt);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : actions);
            }
        });

        return column;
    }

    private Button createIconButton(Node icon, String tooltip,
                                    String styleClass) {

        Button button = new Button();

        button.setGraphic(icon);
        button.setTooltip(new Tooltip(tooltip));
        button.setAccessibleText(tooltip);
        button.getStyleClass().add(styleClass);

        button.setMinSize(30, 28);
        button.setPrefSize(30, 28);

        return button;
    }

    public void setDebts(List<Debt> debts) {
        table.getItems().clear();
        payoffDates.clear();
        projections.clear();

        for (Debt debt : debts) {
            payoffDates.put(debt,
                    new SimpleStringProperty("Calculating..."));
        }

        table.getItems().setAll(debts);

        for (Debt debt : debts) {
            calculateDate(debt);
        }
    }

    private void calculateDate(Debt debt) {
        SimpleStringProperty date = payoffDates.get(debt);

        controller.projectDebtAsync(
                debt, debt.getMinimumPayment(),

                result -> {
                    if (payoffDates.get(debt) != date) {
                        return;
                    }

                    projections.put(debt, result);
                    date.set(getPayoffDate(result));
                    notifyProjection(debt);
                },

                error -> {
                    if (payoffDates.get(debt) != date) {
                        return;
                    }

                    date.set("Unavailable");
                    notifyProjection(debt);
                }
        );
    }

    private String getPayoffDate(DebtPayoffResult result) {

        if (result.getPayoffStatus() ==
                DebtPayoffResult.PayoffStatus.PAYMENT_TOO_LOW) {
            return "Payment too low";
        }

        if (result.getPayoffStatus() ==
                DebtPayoffResult.PayoffStatus.EXCEEDS_MAXIMUM) {
            return "Over " + Validator.MAX_PROJECTION_YEARS
                    + " years";
        }

        return LocalDate.now()
                .plusMonths(result.getMonthsToPayoff())
                .format(DateTimeFormatter.ofPattern("MMM yyyy"));
    }

    private void notifyProjection(Debt debt) {
        if (projectionAction != null) {
            projectionAction.accept(debt);
        }
    }

    public boolean isCalculating(Debt debt) {
        SimpleStringProperty date = payoffDates.get(debt);

        return date != null && date.get().equals("Calculating...");
    }

    public DebtPayoffResult getProjection(Debt debt) {
        return projections.get(debt);
    }

    public TableView<Debt> getTable() {
        return table;
    }

    public void setEditAction(Consumer<Debt> action) {
        editAction = action;
    }

    public void setDeleteAction(Consumer<Debt> action) {
        deleteAction = action;
    }

    public void setProjectionAction(Consumer<Debt> action) {
        projectionAction = action;
    }
}
