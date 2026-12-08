package com.trajectory.app.data;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;



public final class DatabaseManager {

    // Folder that contains Trajectory's database

    private static final Path DATABASE_FOLDER =
            Paths.get(
                    System.getProperty("user.home"),
                    ".trajectory"
            );

    // Full path to the SQLite file

    private static final Path DATABASE_FILE =
            DATABASE_FOLDER.resolve("trajectory.db");

    // JDBC connection string used by the SQLite JDBC driver

    private static final String DATABASE_URL =
            "jdbc:sqlite:"
                    + DATABASE_FILE.toAbsolutePath();

    /**
     * Utility class; objects of DatabaseManager are not needed.
     */
    private DatabaseManager() {
    }


    public static Connection getConnection()
            throws SQLException {

        /*
         * Create ~/.trajectory if it does not already exist
         */
        try {
            Files.createDirectories(DATABASE_FOLDER);
        } catch (IOException e) {
            throw new SQLException(
                    "Unable to create Trajectory database folder.",
                    e
            );
        }

        Connection connection =
                DriverManager.getConnection(DATABASE_URL);

        try (Statement statement =
                     connection.createStatement()) {

            statement.execute(
                    "PRAGMA foreign_keys = ON"
            );


            statement.execute(
                    "PRAGMA busy_timeout = 5000"
            );
        }

        return connection;
    }

    /**
     * debugging or displaying where the
     * database is stored.
     */
    public static Path getDatabasePath() {
        return DATABASE_FILE.toAbsolutePath();
    }
}