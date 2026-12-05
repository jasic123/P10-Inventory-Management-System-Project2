package com.inventory.persistence;


import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database implements AutoCloseable {
    @FunctionalInterface
    public interface SqlWork<T> {
        T run(Connection connection) throws SQLException;
    }

    private final String url;

    public Database(Path directory) {
        try {
            Path absolute = directory.toAbsolutePath().normalize();
            Files.createDirectories(absolute.getParent());
            url = "jdbc:derby:" + absolute + ";create=true";
            initializeSchema();
        } catch (Exception exception) {
            throw new PersistenceException("Unable to initialize Derby database.", exception);
        }
    }

    public Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    public <T> T transaction(SqlWork<T> work) {
        try (Connection connection = openConnection()) {
            connection.setAutoCommit(false);
            connection.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            try {
                T result = work.run(connection);
                connection.commit();
                return result;
            } catch (Exception exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    exception.addSuppressed(rollbackError);
                }
                if (exception instanceof RuntimeException runtimeException) throw runtimeException;
                throw new PersistenceException("Database transaction failed.", exception);
            }
        } catch (SQLException exception) {
            throw new PersistenceException("Database transaction failed.", exception);
        }
    }

    private void initializeSchema() throws SQLException {
        try (Connection connection = openConnection(); Statement statement = connection.createStatement()) {
            if (!tableExists(connection, "PRODUCT")) {
                statement.executeUpdate("CREATE TABLE PRODUCT ("
                        + "PRODUCT_ID VARCHAR(32) PRIMARY KEY,"
                        + "NAME VARCHAR(120) NOT NULL,"
                        + "CATEGORY VARCHAR(80) NOT NULL,"
                        + "UNIT_PRICE DECIMAL(12,2) NOT NULL CHECK (UNIT_PRICE >= 0),"
                        + "QUANTITY INTEGER NOT NULL CHECK (QUANTITY >= 0),"
                        + "SAFETY_STOCK INTEGER NOT NULL CHECK (SAFETY_STOCK >= 0))");
            }
            if (!tableExists(connection, "STOCK_MOVEMENT")) {
                statement.executeUpdate("CREATE TABLE STOCK_MOVEMENT ("
                        + "MOVEMENT_ID VARCHAR(36) PRIMARY KEY,"
                        + "PRODUCT_ID VARCHAR(32) NOT NULL,"
                        + "MOVEMENT_TYPE VARCHAR(10) NOT NULL CHECK "
                        + "(MOVEMENT_TYPE IN ('STOCK_IN','STOCK_OUT')),"
                        + "QUANTITY INTEGER NOT NULL CHECK (QUANTITY > 0),"
                        + "MOVEMENT_TIME TIMESTAMP NOT NULL,"
                        + "NOTE VARCHAR(500),"
                        + "CONSTRAINT FK_MOVEMENT_PRODUCT FOREIGN KEY (PRODUCT_ID) "
                        + "REFERENCES PRODUCT(PRODUCT_ID))");
            }
        }
    }

    private boolean tableExists(Connection connection, String name) throws SQLException {
        try (ResultSet tables = connection.getMetaData().getTables(null, "APP", name, new String[]{"TABLE"})) {
            return tables.next();
        }
    }

    @Override
    public void close() {
        try {
            DriverManager.getConnection(url.substring(0, url.indexOf(';')) + ";shutdown=true");
        } catch (SQLException exception) {
            if (!"08006".equals(exception.getSQLState()) && !"XJ015".equals(exception.getSQLState())) {
                throw new PersistenceException("Unable to shut down Derby cleanly.", exception);
            }
        }
    }
}
