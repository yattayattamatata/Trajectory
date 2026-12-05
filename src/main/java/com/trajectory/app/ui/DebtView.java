package com.trajectory.app.ui;

import com.trajectory.app.controller.Controller;
import com.trajectory.app.model.Debt;
import com.trajectory.app.model.DebtPayoffResult;
import com.trajectory.app.ui.components.Theme;
import com.trajectory.app.ui.components.UIComponents;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class DebtView extends BaseView {

    private final DebtForm form = new DebtForm();
    private final DebtTable debtTable;
    private final DebtProjection projection = new DebtProjection();

    private final Label status = new Label();
    private final Label totalDebt = new Label();
    private final Label monthlyPayments = new Label();
    private final Label activeDebts = new Label();

    private Debt editingDebt;

    public DebtView(Controller controller, Runnable openDashboard) {
        super(controller);
        debtTable = new DebtTable(controller);

        setStyle("-fx-background-color: " + Theme.BG + ";");

        buildLayout(openDashboard);
        configureActions();
        refreshDebts();
    }

    private void buildLayout(Runnable openDashboard) {
        Label title = new Label("Debt Manager");
        title.setStyle("-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + Theme.TEXT + ";");

        Label subtitle = UIComponents.descriptionLabel(
                "Manage your debts and track your payoff progress.");

        VBox heading = new VBox(3, title, subtitle);
        HBox.setHgrow(heading, Priority.ALWAYS);

        Button back = new Button("‹ Back to Dashboard");
        UIComponents.styleSecondaryButton(back);
        back.setOnAction(event -> openDashboard.run());

        HBox header = new HBox(12, heading, back);
        header.setAlignment(Pos.CENTER_LEFT);

        VBox overview = createDebtOverview();
        VBox leftColumn = new VBox(12, form, overview);

        leftColumn.setPrefWidth(260);
        leftColumn.setMinWidth(240);
        leftColumn.setMaxWidth(280);

        VBox.setVgrow(overview, Priority.ALWAYS);
        overview.setMaxHeight(Double.MAX_VALUE);

        VBox tableCard = UIComponents.createCard();
        tableCard.setPadding(new Insets(14));
        tableCard.setSpacing(10);
        tableCard.getChildren().addAll(
                UIComponents.sectionTitle("Your Debts"), debtTable);

        VBox.setVgrow(debtTable, Priority.ALWAYS);

        VBox rightColumn = new VBox(12, tableCard, projection);
        rightColumn.setMinWidth(0);

        VBox.setVgrow(tableCard, Priority.NEVER);
        VBox.setVgrow(projection, Priority.ALWAYS);

        HBox columns = new HBox(12, leftColumn, rightColumn);
        columns.setAlignment(Pos.TOP_LEFT);
        columns.setFillHeight(true);
        HBox.setHgrow(rightColumn, Priority.ALWAYS);

        status.setStyle("-fx-text-fill: " + Theme.MUTED + ";");
        status.setWrapText(true);
        setStatus("");

        VBox content = new VBox(12, header, columns, status);
        content.setPadding(new Insets(18));
        content.setStyle("-fx-background-color: " + Theme.BG + ";");

        VBox.setVgrow(columns, Priority.ALWAYS);

        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setStyle("-fx-background: " + Theme.BG + ";" +
                "-fx-background-color: transparent;" +
                "-fx-padding: 0;");

        setCenter(scroll);
    }

    private VBox createDebtOverview() {
        VBox card = UIComponents.createCard();
        card.setPadding(new Insets(16));
        card.setSpacing(10);

        card.setStyle("-fx-background-color: " + Theme.DEBT_BG + ";" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + Theme.DEBT_BORDER + ";" +
                "-fx-border-radius: 16;");

        totalDebt.setStyle("-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + Theme.DEBT + ";");

        VBox balanceSection = new VBox(3,
                UIComponents.descriptionLabel("Total outstanding debt"),
                totalDebt);

        VBox paymentSection = createOverviewValue(
                "Monthly payments", monthlyPayments);

        VBox countSection = createOverviewValue(
                "Active debts", activeDebts);

        HBox statistics = new HBox(12, paymentSection, countSection);
        HBox.setHgrow(paymentSection, Priority.ALWAYS);
        HBox.setHgrow(countSection, Priority.ALWAYS);

        Region topSpace = new Region();
        Region bottomSpace = new Region();

        VBox.setVgrow(topSpace, Priority.ALWAYS);
        VBox.setVgrow(bottomSpace, Priority.ALWAYS);

        card.getChildren().addAll(
                UIComponents.sectionTitle("Debt Overview"),
                topSpace, balanceSection, bottomSpace, statistics);

        return card;
    }

    private VBox createOverviewValue(String heading, Label value) {
        value.setStyle("-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + Theme.TEXT + ";");

        return new VBox(4,
                UIComponents.descriptionLabel(heading), value);
    }

    private void updateOverview() {
        double payments = 0;
        int count = 0;

        for (Debt debt : controller.getDebts()) {
            if (debt.getBalance() > 0) {
                payments += debt.getMinimumPayment();
                count++;
            }
        }

        totalDebt.setText(UIComponents.formatMoney(
                controller.getTotalDebt()));

        monthlyPayments.setText(UIComponents.formatMoney(payments));
        activeDebts.setText(String.valueOf(count));
    }

    private void configureActions() {
        form.getSaveButton().setOnAction(e -> saveDebt());
        form.getClearButton().setOnAction(e -> clearForm());

        debtTable.setEditAction(debt -> {
            editingDebt = debt;
            form.editDebt(debt);
        });

        debtTable.setDeleteAction(this::deleteDebt);

        debtTable.getTable().getSelectionModel()
                .selectedItemProperty().addListener(
                        (observable, oldDebt, newDebt) ->
                                showProjection(newDebt));

        debtTable.setProjectionAction(debt -> {
            Debt selected = debtTable.getTable()
                    .getSelectionModel().getSelectedItem();

            if (selected == debt) {
                showProjection(debt);
            }
        });
    }

    private void saveDebt() {
        try {
            String name = form.getDebtName();
            double balance = Double.parseDouble(form.getBalance());
            double apr = Double.parseDouble(form.getAPR());
            double payment = Double.parseDouble(form.getPayment());

            Debt savedDebt;

            if (editingDebt == null) {
                savedDebt = controller.createDebt(
                        name, balance, apr, payment);
            } else {
                controller.updateDebt(
                        editingDebt, name, balance, apr, payment);
                savedDebt = editingDebt;
            }

            clearForm();
            refreshDebts(savedDebt);

        } catch (NumberFormatException e) {
            showError("Please enter valid numeric amounts.");
        } catch (RuntimeException e) {
            showError(e.getMessage());
        }
    }

    private void deleteDebt(Debt debt) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete " + debt.getLabel() + "?",
                ButtonType.YES, ButtonType.NO);

        confirmation.setHeaderText("Delete Debt");

        if (confirmation.showAndWait().orElse(ButtonType.NO)
                == ButtonType.YES) {
            try {
                controller.deleteDebt(debt);
                clearForm();
                refreshDebts();
            } catch (RuntimeException e) {
                showError(e.getMessage());
            }
        }
    }

    private void showProjection(Debt debt) {
        projection.clearProjection();

        if (debt == null) {
            finishCalculation();
            return;
        }

        if (debtTable.isCalculating(debt)) {
            form.setDisable(true);
            debtTable.setDisable(true);
            setStatus("Calculating payoff projection...");
            return;
        }

        DebtPayoffResult result = debtTable.getProjection(debt);
        finishCalculation();

        if (result != null) {
            projection.displayProjection(debt, result);
        } else {
            setStatus("Unable to calculate payoff projection.");
        }
    }

    private void setStatus(String message) {
        status.setText(message);
        status.setVisible(!message.isEmpty());
        status.setManaged(!message.isEmpty());
    }

    private void finishCalculation() {
        form.setDisable(false);
        debtTable.setDisable(false);
        setStatus("");
    }

    private void refreshDebts() {
        refreshDebts(null);
    }

    private void refreshDebts(Debt selectedDebt) {
        debtTable.getTable().getSelectionModel().clearSelection();
        projection.clearProjection();
        finishCalculation();

        debtTable.setDebts(controller.getDebts());
        updateOverview();

        if (selectedDebt != null &&
                debtTable.getTable().getItems().contains(selectedDebt)) {
            debtTable.getTable().getSelectionModel().select(selectedDebt);
        } else if (!debtTable.getTable().getItems().isEmpty()) {
            debtTable.getTable().getSelectionModel().selectFirst();
        }
    }

    private void clearForm() {
        editingDebt = null;
        form.clearForm();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Debt Manager");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}