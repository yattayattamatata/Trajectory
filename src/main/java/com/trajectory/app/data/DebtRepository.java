package com.trajectory.app.data;

import com.trajectory.app.model.Debt;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles persistent storage of Debt objects.
 *
 */
public class DebtRepository {

    /**
     * Saves one new Debt.
     */
    public void save(
            int userID,
            Debt debt
    ) {

        try (Connection connection =
                     DatabaseManager.getConnection()) {

            insert(
                    connection,
                    userID,
                    debt
            );

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to save debt.",
                    e
            );
        }
    }

    /**
     * Internal insert method.
     *
     */
    void insert(
            Connection connection,
            int userID,
            Debt debt
    ) throws SQLException {

        String sql = """
                INSERT INTO debts (
                    user_id,
                    label,
                    balance,
                    apr_decimal,
                    minimum_payment
                )
                VALUES (?, ?, ?, ?, ?);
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
                    debt.getLabel()
            );

            statement.setDouble(
                    3,
                    debt.getBalance()
            );

            statement.setDouble(
                    4,
                    debt.getAPRDecimal()
            );

            statement.setDouble(
                    5,
                    debt.getMinimumPayment()
            );

            statement.executeUpdate();

            /*
             * Retrieve the automatically generated debt_id.
             */
            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                if (keys.next()) {

                    debt.setDatabaseID(
                            keys.getInt(1)
                    );
                }
            }
        }
    }

    /**
     * Loads every Debt belonging to one User.
     */
    public List<Debt> findByUserID(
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
                    "Unable to load debts.",
                    e
            );
        }
    }

    List<Debt> findByUserID(
            Connection connection,
            int userID
    ) throws SQLException {

        String sql = """
                SELECT
                    debt_id,
                    label,
                    balance,
                    apr_decimal,
                    minimum_payment
                FROM debts
                WHERE user_id = ?
                ORDER BY debt_id;
                """;

        ArrayList<Debt> debts =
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

                    Debt debt =
                            new Debt(
                                    results.getDouble(
                                            "balance"
                                    ),
                                    results.getDouble(
                                            "apr_decimal"
                                    ),
                                    results.getDouble(
                                            "minimum_payment"
                                    ),
                                    results.getString(
                                            "label"
                                    )
                            );

                    debt.setDatabaseID(
                            results.getInt(
                                    "debt_id"
                            )
                    );

                    debts.add(debt);
                }
            }
        }

        return debts;
    }

    /**
     * Updates an existing Debt.
     */
    public void update(
            Debt debt
    ) {

        String sql = """
                UPDATE debts
                SET
                    label = ?,
                    balance = ?,
                    apr_decimal = ?,
                    minimum_payment = ?
                WHERE debt_id = ?;
                """;

        try (
                Connection connection =
                        DatabaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    debt.getLabel()
            );

            statement.setDouble(
                    2,
                    debt.getBalance()
            );

            statement.setDouble(
                    3,
                    debt.getAPRDecimal()
            );

            statement.setDouble(
                    4,
                    debt.getMinimumPayment()
            );

            statement.setInt(
                    5,
                    debt.getDatabaseID()
            );

            statement.executeUpdate();

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to update debt.",
                    e
            );
        }
    }

    /**
     * Deletes one Debt.
     */
    public void delete(
            Debt debt
    ) {

        String sql = """
                DELETE FROM debts
                WHERE debt_id = ?;
                """;

        try (
                Connection connection =
                        DatabaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    debt.getDatabaseID()
            );

            statement.executeUpdate();

            /*
             * ID 0 means the object is no longer associated
             * with a saved database row.
             */
            debt.setDatabaseID(0);

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to delete debt.",
                    e
            );
        }
    }

    /**
     * Replaces every saved Debt for a User with the
     * current Debt objects in that User's profile.
     *
     */
    void replaceAllForUser(
            Connection connection,
            int userID,
            List<Debt> debts
    ) throws SQLException {

        String deleteSQL = """
                DELETE FROM debts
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
         * Reinsert the current in-memory debts.
         */
        for (Debt debt : debts) {

            debt.setDatabaseID(0);

            insert(
                    connection,
                    userID,
                    debt
            );
        }
    }
}