package com.trajectory.app.ui.dashboard;

import com.trajectory.app.controller.Controller;
import com.trajectory.app.model.User;
import com.trajectory.app.ui.BaseView;
import com.trajectory.app.ui.components.Theme;
import com.trajectory.app.ui.components.UIComponents;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Builds the financial overview page and connects its navigation actions.
 */
public class DashboardView extends BaseView {

    private final DashboardSummary summary;
    private final DashboardBudget budget;
    private final DashboardDebt debt;
    private final DashboardInvestment investment;

    /**
     * Creates the dashboard view component.
     * @param controller the controller providing application operations and data
     */
    public DashboardView(Controller controller) {
        super(controller);

        User user = controller.getCurrentUser();

        summary = new DashboardSummary(user);
        budget = new DashboardBudget(user, summary);
        debt = new DashboardDebt(user);
        investment = new DashboardInvestment(user);

        setStyle(
                "-fx-background-color: " + Theme.BG + ";"
        );

        buildLayout();
    }

    // Builds the main dashboard layout
    private void buildLayout() {
        HBox heading = createHeading();
        GridPane financialCards = createFinancialCards();

        summary.setMaxHeight(Region.USE_PREF_SIZE);

        VBox content = new VBox(
                12,
                heading,
                summary,
                financialCards
        );

        content.setPadding(new Insets(18));

        content.setStyle(
                "-fx-background-color: " + Theme.BG + ";"
        );

        VBox.setVgrow(financialCards, Priority.ALWAYS);

        ScrollPane scroll = new ScrollPane(content);

        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);

        scroll.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        scroll.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        scroll.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-background: " + Theme.BG + ";" +
                        "-fx-padding: 0;"
        );

        setCenter(scroll);
    }

    // Creates the dashboard heading
    private HBox createHeading() {
        Label title = new Label("Financial Overview");

        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + Theme.TEXT + ";"
        );

        Label subtitle = UIComponents.descriptionLabel(
                "Your money. Your future."
        );

        VBox heading = new VBox(3, title, subtitle);

        String currentMonth = LocalDate.now().format(
                DateTimeFormatter.ofPattern(
                        "MMMM yyyy", Locale.US
                )
        );

        Label month = new Label(currentMonth);

        month.setPadding(new Insets(8, 14, 8, 14));

        month.setStyle(
                "-fx-background-color: " + Theme.CARD + ";" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: " + Theme.BORDER + ";" +
                        "-fx-border-radius: 10;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + Theme.NEUTRAL_TEXT + ";"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(
                12, heading, spacer, month
        );

        header.setAlignment(Pos.CENTER_LEFT);

        return header;
    }

    // Creates the lower Bento grid
    private GridPane createFinancialCards() {
        GridPane grid = new GridPane();

        grid.setHgap(12);
        grid.setVgap(12);

        ColumnConstraints leftColumn =
                new ColumnConstraints();

        leftColumn.setPercentWidth(62);

        ColumnConstraints rightColumn =
                new ColumnConstraints();

        rightColumn.setPercentWidth(38);

        grid.getColumnConstraints().addAll(
                leftColumn, rightColumn
        );

        budget.setMinWidth(0);
        debt.setMinWidth(0);
        investment.setMinWidth(0);

        budget.setMaxSize(
                Double.MAX_VALUE, Double.MAX_VALUE
        );

        debt.setMaxSize(
                Double.MAX_VALUE, Double.MAX_VALUE
        );

        investment.setMaxSize(
                Double.MAX_VALUE, Double.MAX_VALUE
        );

        grid.add(budget, 0, 0, 1, 2);
        grid.add(debt, 1, 0);
        grid.add(investment, 1, 1);

        GridPane.setVgrow(budget, Priority.ALWAYS);
        GridPane.setVgrow(debt, Priority.ALWAYS);
        GridPane.setVgrow(investment, Priority.ALWAYS);

        return grid;
    }

    /**
     * Sets the action for opening budget management.
     * @param action the callback to execute for this operation
     */
    public void setBudgetAction(Runnable action) {
        budget.setBudgetAction(action);
    }

    /**
     * Sets the action for opening debt management.
     * @param action the callback to execute for this operation
     */
    public void setDebtAction(Runnable action) {
        debt.setDebtAction(action);
    }

    /**
     * Sets the action for opening investment management.
     * @param action the callback to execute for this operation
     */
    public void setInvestmentAction(Runnable action) {
        investment.setInvestmentAction(action);
    }
}