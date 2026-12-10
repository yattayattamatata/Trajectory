package com.trajectory.app.data;

import com.trajectory.app.model.Investment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles persistent storage of Investment objects.
 */
public class InvestmentRepository {

    /**
     * Saves one new Investment.
     */
    public void save(
            int userID,
            Investment investment
    ) {

        try (Connection connection =
                     DatabaseManager.getConnection()) {

            insert(
                    connection,
                    userID,
                    investment
            );

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to save investment.",
                    e
            );
        }
    }

    /**
     * Internal insert method.
     */
    void insert(
            Connection connection,
            int userID,
            Investment investment
    ) throws SQLException {

        String sql = """
                INSERT INTO investments (
                    user_id,
                    label,
                    balance,
                    apy_decimal,
                    monthly_contribution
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
                    investment.getLabel()
            );

            statement.setDouble(
                    3,
                    investment.getBalance()
            );

            statement.setDouble(
                    4,
                    investment.getAPYDecimal()
            );

            statement.setDouble(
                    5,
                    investment.getMonthlyContribution()
            );

            statement.executeUpdate();

            try (ResultSet keys =
                         statement.getGeneratedKeys()) {

                if (keys.next()) {

                    investment.setDatabaseID(
                            keys.getInt(1)
                    );
                }
            }
        }
    }

    /**
     * Loads all Investments owned by one User.
     */

    public List<Investment> findByUserID(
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
                    "Unable to load investments.",
                    e
            );
        }
    }

    /**
     * Internal load method used by loadFullProfile().
     */

    List<Investment> findByUserID(
            Connection connection,
            int userID
    ) throws SQLException {

        String sql = """
                SELECT
                    investment_id,
                    label,
                    balance,
                    apy_decimal,
                    monthly_contribution
                FROM investments
                WHERE user_id = ?
                ORDER BY investment_id;
                """;

        ArrayList<Investment> investments =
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

                    Investment investment =
                            new Investment(
                                    results.getDouble(
                                            "balance"
                                    ),
                                    results.getDouble(
                                            "apy_decimal"
                                    ),
                                    results.getDouble(
                                            "monthly_contribution"
                                    ),
                                    results.getString(
                                            "label"
                                    )
                            );

                    investment.setDatabaseID(
                            results.getInt(
                                    "investment_id"
                            )
                    );

                    investments.add(
                            investment
                    );
                }
            }
        }

        return investments;
    }

    /**
     * Updates an existing Investment.
     */
    public void update(
            Investment investment
    ) {

        String sql = """
                UPDATE investments
                SET
                    label = ?,
                    balance = ?,
                    apy_decimal = ?,
                    monthly_contribution = ?
                WHERE investment_id = ?;
                """;

        try (
                Connection connection =
                        DatabaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setString(
                    1,
                    investment.getLabel()
            );

            statement.setDouble(
                    2,
                    investment.getBalance()
            );

            statement.setDouble(
                    3,
                    investment.getAPYDecimal()
            );

            statement.setDouble(
                    4,
                    investment.getMonthlyContribution()
            );

            statement.setInt(
                    5,
                    investment.getDatabaseID()
            );

            statement.executeUpdate();

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to update investment.",
                    e
            );
        }
    }

    /**
     * Deletes one Investment.
     */
    public void delete(
            Investment investment
    ) {

        String sql = """
                DELETE FROM investments
                WHERE investment_id = ?;
                """;

        try (
                Connection connection =
                        DatabaseManager.getConnection();

                PreparedStatement statement =
                        connection.prepareStatement(sql)
        ) {

            statement.setInt(
                    1,
                    investment.getDatabaseID()
            );

            statement.executeUpdate();

            investment.setDatabaseID(0);

        } catch (SQLException e) {

            throw new RuntimeException(
                    "Unable to delete investment.",
                    e
            );
        }
    }

    /**
     * Replaces all saved Investments for a User.
     */
    void replaceAllForUser(
            Connection connection,
            int userID,
            List<Investment> investments
    ) throws SQLException {

        String deleteSQL = """
                DELETE FROM investments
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

        for (Investment investment :
                investments) {

            investment.setDatabaseID(0);

            insert(
                    connection,
                    userID,
                    investment
            );
        }
    }
}