package com.trajectory.app.data;

import com.trajectory.app.model.Budget;
import com.trajectory.app.model.BudgetCategory;
import com.trajectory.app.model.BudgetEntry;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles persistent storage of Budget objects
 * and their BudgetEntry objects.
 */
public class BudgetRepository {

    /**
     * Saves a Budget and all of its entries.
     */
    public void save(
            int userID,
            Budget budget
    ) {

        Connection connection = null;

        try {

            connection =
                    DatabaseManager.getConnection();

            connection.setAutoCommit(false);

            insertBudget(
                    connection,
                    userID,
                    budget
            );

            connection.commit();

        } catch (SQLException e) {

            if (connection != null) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
            }

            throw new RuntimeException(
                    "Unable to save budget.",
                    e
            );

        } finally {

            closeConnection(connection);
        }
    }

    /**
     * Inserts a Budget and every BudgetEntry belonging
     * to Budget.
     */
    void insertBudget(
            Connection connection,
            int userID,
            Budget budget
    ) throws SQLException {

        String sql = """
                INSERT INTO budgets (
                    user_id,
                    name,
                    month,
                    year
                )
                VALUES (?, ?, ?, ?);
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS
                     )) {

            statement.setInt(
                    1,
                    userID
            );

            statement.setString(
                    2,
                    budget.getName()
            );

            statement.setInt(
                    3,
                    budget.getMonth()
            );

            statement.setInt(
                    4,
                    budget.getYear()
            );

            statement.executeUpdate();

            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                if (keys.next()) {

                    budget.setDatabaseID(
                            keys.getInt(1)
                    );
                }
            }
        }


        for (BudgetEntry entry :
                budget.getEntries()) {

            insertEntry(
                    connection,
                    budget.getDatabaseID(),
                    entry
            );
        }
    }

    /**
     * Saves one BudgetEntry.
     */
    private void insertEntry(
            Connection connection,
            int budgetID,
            BudgetEntry entry
    ) throws SQLException {

        String sql = """
                INSERT INTO budget_entries (
                    budget_id,
                    custom_description,
                    category,
                    amount
                )
                VALUES (?, ?, ?, ?);
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS
                     )) {

            statement.setInt(
                    1,
                    budgetID
            );


            if (
                    entry.getBudgetCategory()
                            == BudgetCategory.OTHER_INCOME
                            ||
                            entry.getBudgetCategory()
                                    == BudgetCategory.OTHER_EXPENSE
            ) {

                statement.setString(
                        2,
                        entry.getDescription()
                );

            } else {

                statement.setNull(
                        2,
                        Types.VARCHAR
                );
            }


            statement.setString(
                    3,
                    entry.getBudgetCategory().name()
            );

            statement.setDouble(
                    4,
                    entry.getAmount()
            );

            statement.executeUpdate();

            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                if (keys.next()) {

                    entry.setDatabaseID(
                            keys.getInt(1)
                    );
                }
            }
        }
    }

    /**
     * Loads every Budget belonging to one User.
     */
    public List<Budget> findByUserID(
            int userID
    ) {

        try (Connection connection =
                     DatabaseManager.getConnection()) {

            return findByUserID(
                    connection,
                    userID
            );

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to load budgets.",
                    e
            );
        }
    }

    /**
     * Internal version used by loadFullProfile().
     */
    List<Budget> findByUserID(
            Connection connection,
            int userID
    ) throws SQLException {

        String sql = """
                SELECT
                    budget_id,
                    name,
                    month,
                    year
                FROM budgets
                WHERE user_id = ?
                ORDER BY year, month, budget_id;
                """;

        ArrayList<Budget> budgets =
                new ArrayList<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(
                    1,
                    userID
            );

            try (ResultSet results =
                         statement.executeQuery()) {

                while (results.next()) {

                    Budget budget =
                            new Budget(
                                    results.getString(
                                            "name"
                                    ),
                                    results.getInt(
                                            "month"
                                    ),
                                    results.getInt(
                                            "year"
                                    )
                            );

                    budget.setDatabaseID(
                            results.getInt(
                                    "budget_id"
                            )
                    );

                    loadEntries(
                            connection,
                            budget
                    );

                    budgets.add(
                            budget
                    );
                }
            }
        }

        return budgets;
    }

    /**
     * Loads every BudgetEntry belonging to one Budget.
     */
    private void loadEntries(
            Connection connection,
            Budget budget
    ) throws SQLException {

        String sql = """
                SELECT
                    entry_id,
                    custom_description,
                    category,
                    amount
                FROM budget_entries
                WHERE budget_id = ?
                ORDER BY entry_id;
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(
                    1,
                    budget.getDatabaseID()
            );

            try (ResultSet results =
                         statement.executeQuery()) {

                while (results.next()) {


                    BudgetCategory category =
                            BudgetCategory.valueOf(
                                    results.getString(
                                            "category"
                                    )
                            );

                    String description =
                            results.getString(
                                    "custom_description"
                            );

                    BudgetEntry entry =
                            new BudgetEntry(
                                    description,
                                    category,
                                    results.getDouble(
                                            "amount"
                                    )
                            );

                    entry.setDatabaseID(
                            results.getInt(
                                    "entry_id"
                            )
                    );

                    budget.addEntry(
                            entry
                    );
                }
            }
        }
    }

    /**
     * Updates one Budget.
     */
    public void update(
            Budget budget
    ) {

        String updateBudgetSQL = """
                UPDATE budgets
                SET
                    name = ?,
                    month = ?,
                    year = ?
                WHERE budget_id = ?;
                """;

        String deleteEntriesSQL = """
                DELETE FROM budget_entries
                WHERE budget_id = ?;
                """;

        Connection connection = null;

        try {

            connection =
                    DatabaseManager.getConnection();

            connection.setAutoCommit(false);

            /*
             * Update basic Budget information.
             */
            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 updateBudgetSQL
                         )) {

                statement.setString(
                        1,
                        budget.getName()
                );

                statement.setInt(
                        2,
                        budget.getMonth()
                );

                statement.setInt(
                        3,
                        budget.getYear()
                );

                statement.setInt(
                        4,
                        budget.getDatabaseID()
                );

                statement.executeUpdate();
            }

            /*
             * Remove previously stored entries.
             */
            try (PreparedStatement statement =
                         connection.prepareStatement(
                                 deleteEntriesSQL
                         )) {

                statement.setInt(
                        1,
                        budget.getDatabaseID()
                );

                statement.executeUpdate();
            }

            /*
             * Save the current entries.
             */
            for (BudgetEntry entry :
                    budget.getEntries()) {

                entry.setDatabaseID(0);

                insertEntry(
                        connection,
                        budget.getDatabaseID(),
                        entry
                );
            }

            connection.commit();

        } catch (SQLException e) {

            if (connection != null) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
            }

            throw new RuntimeException(
                    "Unable to update budget.",
                    e
            );

        } finally {

            closeConnection(connection);
        }
    }

    public void delete(
            Budget budget
    ) {

        String sql = """
                DELETE FROM budgets
                WHERE budget_id = ?;
                """;

        try (
                Connection connection =
                        DatabaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    budget.getDatabaseID()
            );

            statement.executeUpdate();

            budget.setDatabaseID(0);

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to delete budget.",
                    e
            );
        }
    }

    /**
     * Replaces every saved Budget for a User.
     */
    void replaceAllForUser(
            Connection connection,
            int userID,
            List<Budget> budgets
    ) throws SQLException {

        String deleteSQL = """
                DELETE FROM budgets
                WHERE user_id = ?;
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(
                             deleteSQL
                     )) {

            statement.setInt(
                    1,
                    userID
            );

            statement.executeUpdate();
        }

        /*
         * Save the current Budget objects and entries.
         */
        for (Budget budget :
                budgets) {

            budget.setDatabaseID(0);


            for (BudgetEntry entry :
                    budget.getEntries()) {

                entry.setDatabaseID(0);
            }

            insertBudget(
                    connection,
                    userID,
                    budget
            );
        }
    }

    /**
     * Small helper for transaction methods.
     */
    private void closeConnection(
            Connection connection
    ) {

        if (connection != null) {

            try {
                connection.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
