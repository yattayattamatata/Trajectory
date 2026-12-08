
package com.trajectory.app.controller;

import com.trajectory.app.model.*;
import com.trajectory.app.data.*;
import com.trajectory.app.validation.Validator;
import com.trajectory.app.validation.TimeCategory;

import javafx.concurrent.Task;
import javafx.scene.Node;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Coordinates the views, financial models and database repositories. */
public class Controller {

    private User currentUser;

    private final UserRepository userRepository = new UserRepository();
    private final DebtRepository debtRepository = new DebtRepository();
    private final BudgetRepository budgetRepository = new BudgetRepository();
    private final InvestmentRepository investmentRepository = new InvestmentRepository();

    // Processes one background calculation at a time.
    private final ExecutorService calculationExecutor =
            Executors.newSingleThreadExecutor(runnable -> {
                Thread thread = new Thread(runnable);
                thread.setDaemon(true);
                return thread;
            });

    // ==================== PROFILE ====================

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        currentUser = user;
    }

    public List<User> getProfiles() {
        return userRepository.findAll();
    }

    public void createProfile(String name) {
        checkValidation(Validator.validateName("Profile name", name));

        User user = new User(name.trim());
        userRepository.save(user);
        currentUser = user;
    }

    public void loadUser(int userID) {
        User user = userRepository.loadFullProfile(userID);

        if (user == null) {
            throw new IllegalArgumentException(
                    "Unable to find the selected profile.");
        }

        currentUser = user;
    }

    public void clearActiveUser() {
        currentUser = null;
    }

    // ==================== DEBT ====================

    public ArrayList<Debt> getDebts() {
        return currentUser == null
                ? new ArrayList<>()
                : currentUser.getDebts();
    }

    public Debt createDebt(String name, double balance,
                           double apr, double payment) {
        checkActiveUser();
        validateDebt(name, balance, apr, payment);

        Debt debt = new Debt(
                balance, apr / 100.0, payment, name.trim());

        debtRepository.save(currentUser.getDatabaseID(), debt);
        currentUser.addDebt(debt);

        return debt;
    }

    public void updateDebt(Debt debt, String name, double balance,
                           double apr, double payment) {
        checkOwnership(getDebts(), debt);
        validateDebt(name, balance, apr, payment);

        Debt updated = new Debt(
                balance, apr / 100.0, payment, name.trim());

        updated.setDatabaseID(debt.getDatabaseID());
        debtRepository.update(updated);

        debt.setLabel(name.trim());
        debt.setBalance(balance);
        debt.setAPRDecimal(apr / 100.0);
        debt.setMinimumPayment(payment);
    }

    public void deleteDebt(Debt debt) {
        checkOwnership(getDebts(), debt);

        debtRepository.delete(debt);
        currentUser.removeDebt(debt);
    }

    public double getTotalDebt() {
        checkActiveUser();
        return currentUser.getTotalDebt();
    }

    // ==================== BUDGET ====================

    public ArrayList<Budget> getBudgets() {
        return currentUser == null
                ? new ArrayList<>()
                : currentUser.getBudgets();
    }

    public Budget createBudget(String name, int month, int year) {
        checkActiveUser();
        validateBudget(name, month, year);

        Budget budget = new Budget(name.trim(), month, year);

        budgetRepository.save(currentUser.getDatabaseID(), budget);
        currentUser.addBudget(budget);

        return budget;
    }

    /** Saves a new budget and its first entry together. */
    public Budget createBudgetWithEntry(
            String name, int month, int year,
            String description, BudgetCategory category,
            double amount) {

        checkActiveUser();
        validateBudget(name, month, year);
        validateEntry(description, category, amount);

        Budget budget = new Budget(name.trim(), month, year);

        budget.addEntry(
                new BudgetEntry(description, category, amount));

        budgetRepository.save(currentUser.getDatabaseID(), budget);
        currentUser.addBudget(budget);

        return budget;
    }

    public void updateBudget(Budget budget, String name,
                             int month, int year) {
        checkOwnership(getBudgets(), budget);
        validateBudget(name, month, year);

        Budget updated = copyBudget(budget);

        updated.setName(name.trim());
        updated.setMonth(month);
        updated.setYear(year);

        budgetRepository.update(updated);

        budget.setName(name.trim());
        budget.setMonth(month);
        budget.setYear(year);

        syncEntryIDs(budget, updated);
    }

    public void deleteBudget(Budget budget) {
        checkOwnership(getBudgets(), budget);

        budgetRepository.delete(budget);
        currentUser.removeBudget(budget);
    }

    public void addBudgetEntry(Budget budget, String description,
                               BudgetCategory category, double amount) {
        checkOwnership(getBudgets(), budget);
        validateEntry(description, category, amount);

        Budget updated = copyBudget(budget);

        BudgetEntry entry =
                new BudgetEntry(description, category, amount);

        updated.addEntry(entry);
        budgetRepository.update(updated);

        budget.addEntry(entry);
        syncEntryIDs(budget, updated);
    }

    public void updateBudgetEntry(
            Budget budget, BudgetEntry entry,
            String description, BudgetCategory category,
            double amount) {

        checkOwnership(getBudgets(), budget);
        checkOwnership(budget.getEntries(), entry);
        validateEntry(description, category, amount);

        int index = budget.getEntries().indexOf(entry);

        Budget updated = copyBudget(budget);
        BudgetEntry updatedEntry = updated.getEntries().get(index);

        updatedEntry.setDescription(description);
        updatedEntry.setBudgetCategory(category);
        updatedEntry.setAmount(amount);

        budgetRepository.update(updated);

        entry.setDescription(description);
        entry.setBudgetCategory(category);
        entry.setAmount(amount);

        syncEntryIDs(budget, updated);
    }

    public void deleteBudgetEntry(Budget budget, BudgetEntry entry) {
        checkOwnership(getBudgets(), budget);
        checkOwnership(budget.getEntries(), entry);

        int index = budget.getEntries().indexOf(entry);

        Budget updated = copyBudget(budget);

        updated.removeEntry(updated.getEntries().get(index));
        budgetRepository.update(updated);

        budget.removeEntry(entry);
        syncEntryIDs(budget, updated);
    }

    // Uses the existing Budget model calculations.

    public double calculateTotalIncome(Budget budget) {
        checkOwnership(getBudgets(), budget);
        return budget.calculateTotalIncome();
    }

    public double calculateTotalExpense(Budget budget) {
        checkOwnership(getBudgets(), budget);
        return budget.calculateTotalExpense();
    }

    public double calculateRemainingBudget(Budget budget) {
        checkOwnership(getBudgets(), budget);
        return budget.calculateRemainingBudget();
    }

    // ==================== MONTHLY BUDGET ====================

    /** Retrieves budgets belonging to the selected month and year. */
    public List<Budget> getMonthlyBudgets(int month, int year) {
        checkActiveUser();
        validateBudget("Monthly Budget", month, year);

        return getBudgets().stream()
                .filter(budget -> budget.getMonth() == month
                        && budget.getYear() == year)
                .toList();
    }

    /** Finds the saved monthly budget that owns an entry. */
    public Budget findEntryBudget(int month, int year,
                                  BudgetEntry entry) {
        if (entry == null) return null;

        for (Budget budget : getMonthlyBudgets(month, year)) {
            for (BudgetEntry existing : budget.getEntries()) {
                if (existing == entry) return budget;
            }
        }

        return null;
    }

    /** Combines monthly entries into a temporary budget for display. */
    public Budget getMonthlySummary(int month, int year) {
        List<Budget> budgets = getMonthlyBudgets(month, year);

        Budget summary = new Budget(
                monthlyBudgetName(month, year), month, year);

        for (Budget budget : budgets) {
            for (BudgetEntry entry : budget.getEntries()) {
                summary.addEntry(entry);
            }
        }

        return summary;
    }

    /** Adds an entry to an existing budget or creates a new monthly budget. */
    public void addMonthlyEntry(int month, int year,
                                BudgetEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException(
                    "Please enter valid budget details.");
        }

        Budget existing = getMonthlyBudgets(month, year).stream()
                .min(Comparator.comparingInt(Budget::getDatabaseID))
                .orElse(null);

        String description = entry.getCustomDescription();
        BudgetCategory category = entry.getBudgetCategory();
        double amount = entry.getAmount();

        if (existing == null) {
            createBudgetWithEntry(
                    monthlyBudgetName(month, year),
                    month, year, description, category, amount);
        } else {
            addBudgetEntry(existing, description, category, amount);
        }
    }

    private String monthlyBudgetName(int month, int year) {
        return Month.of(month)
                .getDisplayName(TextStyle.FULL, Locale.US)
                + " " + year;
    }

    // ==================== INVESTMENT ====================

    public ArrayList<Investment> getInvestments() {
        return currentUser == null
                ? new ArrayList<>()
                : currentUser.getInvestments();
    }

    public Investment createInvestment(String name, double balance,
                                       double apy, double contribution) {
        checkActiveUser();
        validateInvestment(name, balance, apy, contribution);

        Investment investment = new Investment(
                balance, apy / 100.0, contribution, name.trim());

        investmentRepository.save(
                currentUser.getDatabaseID(), investment);

        currentUser.addInvestment(investment);

        return investment;
    }

    public void updateInvestment(Investment investment, String name,
                                 double balance, double apy,
                                 double contribution) {
        checkOwnership(getInvestments(), investment);
        validateInvestment(name, balance, apy, contribution);

        Investment updated = new Investment(
                balance, apy / 100.0, contribution, name.trim());

        updated.setDatabaseID(investment.getDatabaseID());
        investmentRepository.update(updated);

        investment.setLabel(name.trim());
        investment.setBalance(balance);
        investment.setAPYDecimal(apy / 100.0);
        investment.setMonthlyContribution(contribution);
    }

    public void deleteInvestment(Investment investment) {
        checkOwnership(getInvestments(), investment);

        investmentRepository.delete(investment);
        currentUser.removeInvestment(investment);
    }

    public double getTotalInvested() {
        checkActiveUser();
        return currentUser.getTotalInvested();
    }

    // ==================== CALCULATIONS ====================

    public DebtPayoffResult projectDebt(Debt debt, double payment) {
        if (debt == null) {
            throw new IllegalArgumentException(
                    "Please select a debt.");
        }

        checkValidation(Validator.validatePayment(
                "Monthly payment", numberText(payment)));

        return debt.projectPayoffTimeline(payment);
    }

    /** Holds the calculated investment projection for the UI. */
    public record InvestmentProjection(
            ArrayList<Double> balances,
            double startingBalance,
            double endingBalance,
            double totalContributions,
            double estimatedEarnings,
            int months) {
    }

    /** Validates and converts the selected projection period into months. */
    private int getProjectionMonths(int period, boolean useMonths) {
        TimeCategory unit = useMonths
                ? TimeCategory.MONTH
                : TimeCategory.YEAR;

        String label = useMonths
                ? "Projection months"
                : "Projection years";

        checkValidation(Validator.validateTimePeriod(
                label, String.valueOf(period), unit));

        return useMonths ? period : period * 12;
    }

    /** Uses the Investment model to calculate the graph and summary. */
    public InvestmentProjection calculateInvestmentProjection(
            double balance, double apy, double contribution,
            int period, boolean useMonths) {

        validateInvestment("Projection", balance, apy, contribution);

        int months = getProjectionMonths(period, useMonths);
        double years = months / 12.0;

        Investment investment = new Investment(
                balance, apy / 100.0, contribution, "Projection");

        ArrayList<Double> balances =
                investment.growthOverTime(years);

        double endingBalance =
                investment.calculateFinalBalance(years);

        double totalContributions =
                investment.calculateTotalContributions(years);

        double estimatedEarnings =
                investment.calculateEarnings(years);

        if (!Double.isFinite(endingBalance)
                || !Double.isFinite(totalContributions)
                || !Double.isFinite(estimatedEarnings)) {

            throw new IllegalArgumentException(
                    "The projection exceeds the supported calculation range.");
        }

        for (double projectedBalance : balances) {
            if (!Double.isFinite(projectedBalance)) {
                throw new IllegalArgumentException(
                        "The projection exceeds the supported calculation range.");
            }
        }

        return new InvestmentProjection(
                balances,
                balance,
                endingBalance,
                totalContributions,
                estimatedEarnings,
                months
        );
    }

    // ==================== BACKGROUND TASKS ====================

    public void projectDebtAsync(
            Debt debt, double payment,
            Consumer<DebtPayoffResult> onSuccess,
            Consumer<Throwable> onFailure,
            Node... controls) {

        if (debt == null) {
            onFailure.accept(new IllegalArgumentException(
                    "Please select a debt."));
            return;
        }

        // Copies the debt so changes cannot affect the calculation.
        Debt snapshot = new Debt(
                debt.getBalance(),
                debt.getAPRDecimal(),
                debt.getMinimumPayment(),
                debt.getLabel());

        runCalculation(
                () -> projectDebt(snapshot, payment),
                onSuccess, onFailure, controls);
    }

    /** Calculates the investment graph and summary in the background. */
    public void calculateInvestmentProjectionAsync(
            double balance, double apy, double contribution,
            int period, boolean useMonths,
            Consumer<InvestmentProjection> onSuccess,
            Consumer<Throwable> onFailure,
            Node... controls) {

        runCalculation(
                () -> calculateInvestmentProjection(
                        balance, apy, contribution, period, useMonths),
                onSuccess, onFailure, controls
        );
    }

    // Creates and runs a background task for either projection.
    private <T> void runCalculation(
            Supplier<T> calculation,
            Consumer<T> onSuccess,
            Consumer<Throwable> onFailure,
            Node... controls) {

        Task<T> task = new Task<T>() {
            @Override
            protected T call() {
                return calculation.get();
            }
        };

        boolean[] previousStates = new boolean[controls.length];

        for (int i = 0; i < controls.length; i++) {
            previousStates[i] = controls[i].isDisable();
            controls[i].setDisable(true);
        }

        task.setOnSucceeded(event -> {
            restoreControls(controls, previousStates);
            onSuccess.accept(task.getValue());
        });

        task.setOnFailed(event -> {
            restoreControls(controls, previousStates);
            onFailure.accept(task.getException());
        });

        task.setOnCancelled(event ->
                restoreControls(controls, previousStates));

        try {
            calculationExecutor.execute(task);
        } catch (RuntimeException exception) {
            restoreControls(controls, previousStates);
            onFailure.accept(exception);
        }
    }

    private void restoreControls(Node[] controls,
                                 boolean[] previousStates) {
        for (int i = 0; i < controls.length; i++) {
            controls[i].setDisable(previousStates[i]);
        }
    }

    // ==================== VALIDATION ====================

    private void checkActiveUser() {
        if (currentUser == null
                || currentUser.getDatabaseID() <= 0) {

            throw new IllegalStateException(
                    "Please select a saved user profile.");
        }
    }

    private <T> void checkOwnership(List<T> records, T record) {
        checkActiveUser();

        if (record == null || !records.contains(record)) {
            throw new IllegalArgumentException(
                    "The selected record does not belong to the active profile.");
        }
    }

    /** Converts a Validator error into an exception for the UI. */
    private void checkValidation(String error) {
        if (error != null) {
            throw new IllegalArgumentException(error);
        }
    }

    /** Converts numeric values without using scientific notation. */
    private String numberText(double value) {
        if (!Double.isFinite(value)) {
            return String.valueOf(value);
        }

        return BigDecimal.valueOf(value).toPlainString();
    }

    private void validateDebt(String name, double balance,
                              double apr, double payment) {

        checkValidation(Validator.validateName(
                "Debt name", name));

        checkValidation(Validator.validateMoney(
                "Balance", numberText(balance)));

        checkValidation(Validator.validateRate(
                "APR", numberText(apr)));

        checkValidation(Validator.validatePayment(
                "Monthly payment", numberText(payment)));
    }

    private void validateInvestment(String name, double balance,
                                    double apy, double contribution) {

        checkValidation(Validator.validateName(
                "Investment name", name));

        checkValidation(Validator.validateMoney(
                "Current balance", numberText(balance)));

        checkValidation(Validator.validateRate(
                "Expected return rate", numberText(apy)));

        checkValidation(Validator.validateMoney(
                "Monthly contribution", numberText(contribution)));
    }

    private void validateBudget(String name, int month, int year) {
        checkValidation(Validator.validateName(
                "Budget name", name));

        // Calendar dates are different from projection periods.
        if (month < 1 || month > 12 || year < 1) {
            throw new IllegalArgumentException(
                    "Please enter a valid month and year.");
        }
    }

    private void validateEntry(String description,
                               BudgetCategory category,
                               double amount) {

        checkValidation(Validator.validateMoney(
                "Amount", numberText(amount)));

        if (category == null) {
            throw new IllegalArgumentException(
                    "Please select a category.");
        }

        if (category == BudgetCategory.OTHER_INCOME
                || category == BudgetCategory.OTHER_EXPENSE) {

            checkValidation(Validator.validateName(
                    "Description", description));
        }
    }

    // ==================== BUDGET HELPERS ====================

    private Budget copyBudget(Budget budget) {
        Budget copy = new Budget(
                budget.getName(),
                budget.getMonth(),
                budget.getYear());

        copy.setDatabaseID(budget.getDatabaseID());

        for (BudgetEntry entry : budget.getEntries()) {
            BudgetEntry entryCopy = new BudgetEntry(
                    entry.getCustomDescription(),
                    entry.getBudgetCategory(),
                    entry.getAmount());

            entryCopy.setDatabaseID(entry.getDatabaseID());
            copy.addEntry(entryCopy);
        }

        return copy;
    }

    private void syncEntryIDs(Budget budget, Budget saved) {
        ArrayList<BudgetEntry> entries = budget.getEntries();
        ArrayList<BudgetEntry> savedEntries = saved.getEntries();

        for (int i = 0; i < entries.size(); i++) {
            entries.get(i).setDatabaseID(
                    savedEntries.get(i).getDatabaseID());
        }
    }
}
