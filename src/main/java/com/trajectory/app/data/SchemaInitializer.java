package com.trajectory.app.data;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Creates the database schema used by Trajectory.
 *
 */
public final class SchemaInitializer {

    private SchemaInitializer() {
    }

    /**
     * Creates all required database tables and indexes.
     */
    public static void initialize() {

        /*
         * represents one Trajectory user profile.
         */
        String createUsers = """
                CREATE TABLE IF NOT EXISTS users (
                    user_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL
                        CHECK(length(trim(name)) > 0)
                );
                """;

        String createDebts = """
                CREATE TABLE IF NOT EXISTS debts (
                    debt_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    label TEXT NOT NULL
                        CHECK(length(trim(label)) > 0),
                    balance REAL NOT NULL
                        CHECK(balance >= 0),
                    apr_decimal REAL NOT NULL
                        CHECK(apr_decimal >= 0 AND apr_decimal <= 1),
                    minimum_payment REAL NOT NULL
                        CHECK(minimum_payment > 0),

                    FOREIGN KEY (user_id)
                        REFERENCES users(user_id)
                        ON DELETE CASCADE
                );
                """;

        /*
         * Every Investment belongs to exactly one User.
         *
         */
        String createInvestments = """
                CREATE TABLE IF NOT EXISTS investments (
                    investment_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    label TEXT NOT NULL
                        CHECK(length(trim(label)) > 0),
                    balance REAL NOT NULL
                        CHECK(balance >= 0),
                    apy_decimal REAL NOT NULL
                        CHECK(apy_decimal >= 0 AND apy_decimal <= 1),
                    monthly_contribution REAL NOT NULL
                        CHECK(monthly_contribution >= 0),

                    FOREIGN KEY (user_id)
                        REFERENCES users(user_id)
                        ON DELETE CASCADE
                );
                """;

        /*
         * Every Budget belongs to a User.
         */
        String createBudgets = """
                CREATE TABLE IF NOT EXISTS budgets (
                    budget_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    name TEXT NOT NULL
                        CHECK(length(trim(name)) > 0),
                    month INTEGER NOT NULL
                        CHECK(month BETWEEN 1 AND 12),
                    year INTEGER NOT NULL
                        CHECK(year > 0),

                    FOREIGN KEY (user_id)
                        REFERENCES users(user_id)
                        ON DELETE CASCADE
                );
                """;

        /*
         *
         * category stores the Java enum name:
         *
         *      SALARY
         *      GROCERIES
         *      OTHER_EXPENSE
         *
         * custom_description is mainly used for OTHER_INCOME
         * and OTHER_EXPENSE.
         */
        String createBudgetEntries = """
                CREATE TABLE IF NOT EXISTS budget_entries (
                    entry_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    budget_id INTEGER NOT NULL,
                    custom_description TEXT,
                    category TEXT NOT NULL,
                    amount REAL NOT NULL
                        CHECK(amount >= 0),

                    FOREIGN KEY (budget_id)
                        REFERENCES budgets(budget_id)
                        ON DELETE CASCADE
                );
                """;

        /*
         * Indexes help SQLite find all records belonging
         * to a particular User or Budget more efficiently.
         */
        String indexDebts = """
                CREATE INDEX IF NOT EXISTS idx_debts_user
                ON debts(user_id);
                """;

        String indexInvestments = """
                CREATE INDEX IF NOT EXISTS idx_investments_user
                ON investments(user_id);
                """;

        String indexBudgets = """
                CREATE INDEX IF NOT EXISTS idx_budgets_user
                ON budgets(user_id);
                """;

        String indexBudgetEntries = """
                CREATE INDEX IF NOT EXISTS idx_entries_budget
                ON budget_entries(budget_id);
                """;

        try (
                Connection connection =
                        DatabaseManager.getConnection();

                Statement statement =
                        connection.createStatement()
        ) {

            statement.executeUpdate(createUsers);
            statement.executeUpdate(createDebts);
            statement.executeUpdate(createInvestments);
            statement.executeUpdate(createBudgets);
            statement.executeUpdate(createBudgetEntries);

            statement.executeUpdate(indexDebts);
            statement.executeUpdate(indexInvestments);
            statement.executeUpdate(indexBudgets);
            statement.executeUpdate(indexBudgetEntries);

            System.out.println(
                    "Trajectory database ready at:"
            );

            System.out.println(
                    DatabaseManager.getDatabasePath()
            );

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to initialize Trajectory database.",
                    e
            );
        }
    }
}