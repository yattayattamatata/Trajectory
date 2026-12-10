package com.trajectory.app.data;

import com.trajectory.app.model.Budget;
import com.trajectory.app.model.Debt;
import com.trajectory.app.model.Investment;
import com.trajectory.app.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles persistent storage of User profiles.
 *
 */
public class UserRepository {

    private final DebtRepository debtRepository =
            new DebtRepository();

    private final InvestmentRepository investmentRepository =
            new InvestmentRepository();

    private final BudgetRepository budgetRepository =
            new BudgetRepository();

    /**
     * Saves one new User.
     */
    public void save(
            User user
    ) {

        try (Connection connection =
                     DatabaseManager.getConnection()) {

            insertUser(
                    connection,
                    user
            );

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to save user.",
                    e
            );
        }
    }

    /**
     * Internal method used when a transaction already has an open Connection
     */
    private void insertUser(
            Connection connection,
            User user
    ) throws SQLException {

        String sql = """
                INSERT INTO users (name)
                VALUES (?);
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(
                             sql,
                             Statement.RETURN_GENERATED_KEYS
                     )) {

            statement.setString(
                    1,
                    user.getName()
            );

            statement.executeUpdate();

            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                if (keys.next()) {

                    user.setDatabaseID(
                            keys.getInt(1)
                    );
                }
            }
        }
    }

    /**
     * Updates the basic User row
     */
    public void update(
            User user
    ) {

        try (Connection connection =
                     DatabaseManager.getConnection()) {

            updateUser(
                    connection,
                    user
            );

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to update user.",
                    e
            );
        }
    }

    /**
     * Internal User update.
     */
    private void updateUser(
            Connection connection,
            User user
    ) throws SQLException {

        String sql = """
                UPDATE users
                SET name = ?
                WHERE user_id = ?;
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(
                    1,
                    user.getName()
            );

            statement.setInt(
                    2,
                    user.getDatabaseID()
            );

            statement.executeUpdate();
        }
    }

    /**
     * Loads one basic User row.
     *
     */
    public User findByID(
            int userID
    ) {

        try (Connection connection =
                     DatabaseManager.getConnection()) {

            return findByID(
                    connection,
                    userID
            );

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to load user.",
                    e
            );
        }
    }

    /**
     * Internal version that uses an existing Connection.
     */
    private User findByID(
            Connection connection,
            int userID
    ) throws SQLException {

        String sql = """
                SELECT
                    user_id,
                    name
                FROM users
                WHERE user_id = ?;
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(
                    1,
                    userID
            );

            try (ResultSet results =
                         statement.executeQuery()) {

                if (results.next()) {

                    User user =
                            new User(
                                    results.getString(
                                            "name"
                                    )
                            );

                    user.setDatabaseID(
                            results.getInt(
                                    "user_id"
                            )
                    );

                    return user;
                }
            }
        }

        return null;
    }

    /**
     * Loads all saved profiles.
     */
    public List<User> findAll() {

        String sql = """
                SELECT
                    user_id,
                    name
                FROM users
                ORDER BY name, user_id;
                """;

        ArrayList<User> users =
                new ArrayList<>();

        try (
                Connection connection =
                        DatabaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet results =
                        statement.executeQuery()
        ) {

            while (results.next()) {

                User user =
                        new User(
                                results.getString(
                                        "name"
                                )
                        );

                user.setDatabaseID(
                        results.getInt(
                                "user_id"
                        )
                );

                users.add(
                        user
                );
            }

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to load users.",
                    e
            );
        }

        return users;
    }

    public void delete(
            User user
    ) {

        String sql = """
                DELETE FROM users
                WHERE user_id = ?;
                """;

        try (
                Connection connection =
                        DatabaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    user.getDatabaseID()
            );

            statement.executeUpdate();

            user.setDatabaseID(0);

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to delete user.",
                    e
            );
        }
    }


    public User loadFullProfile(
            int userID
    ) {

        try (Connection connection =
                     DatabaseManager.getConnection()) {

            /*
             * First load the basic user.
             */
            User user =
                    findByID(
                            connection,
                            userID
                    );

            if (user == null) {
                return null;
            }

            /*
             * Restore Debts.
             */
            List<Debt> debts =
                    debtRepository.findByUserID(
                            connection,
                            userID
                    );

            for (Debt debt :
                    debts) {

                user.addDebt(
                        debt
                );
            }

            /*
             * Restore Investments.
             */
            List<Investment> investments =
                    investmentRepository.findByUserID(
                            connection,
                            userID
                    );

            for (Investment investment :
                    investments) {

                user.addInvestment(
                        investment
                );
            }

            /*
             * Restore Budgets.
             *
             * BudgetRepository also restores each
             * BudgetEntry.
             */
            List<Budget> budgets =
                    budgetRepository.findByUserID(
                            connection,
                            userID
                    );

            for (Budget budget :
                    budgets) {

                user.addBudget(
                        budget
                );
            }

            return user;

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to load complete profile.",
                    e
            );
        }
    }

    /**
     * SAVE PROFILE
     *
     */
    public void saveFullProfile(
            User user
    ) {

        Connection connection = null;

        try {

            connection =
                    DatabaseManager.getConnection();

            /*
             * Prevent partial profile saves.
             */
            connection.setAutoCommit(false);

            /*
             * databaseID == 0 means this User has
             * never been saved.
             */
            if (user.getDatabaseID() == 0) {

                insertUser(
                        connection,
                        user
                );

            } else {

                updateUser(
                        connection,
                        user
                );
            }

            int userID =
                    user.getDatabaseID();

            /*
             * Synchronize the financial records with
             * the current User object.
             */
            debtRepository.replaceAllForUser(
                    connection,
                    userID,
                    user.getDebts()
            );

            investmentRepository.replaceAllForUser(
                    connection,
                    userID,
                    user.getInvestments()
            );

            budgetRepository.replaceAllForUser(
                    connection,
                    userID,
                    user.getBudgets()
            );

            /*
             * Everything succeeded.
             */
            connection.commit();

        } catch (SQLException e) {

            /*
             * If anything failed, undo the entire save.
             */
            if (connection != null) {

                try {
                    connection.rollback();

                } catch (SQLException rollbackError) {

                    e.addSuppressed(
                            rollbackError
                    );
                }
            }

            throw new RuntimeException(
                    "Unable to save complete profile.",
                    e
            );

        } finally {

            if (connection != null) {

                try {
                    connection.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
}