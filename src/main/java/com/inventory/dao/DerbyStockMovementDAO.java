package com.inventory.dao;

import com.inventory.model.StockMovement;
import com.inventory.persistence.Database;
import com.inventory.persistence.PersistenceException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public final class DerbyStockMovementDAO implements StockMovementDao {
    private final Database database;

    public DerbyStockMovementDAO(Database database) { this.database = database; }

    @Override
    public List<StockMovement> findAllNewestFirst() {
        String sql = "SELECT * FROM STOCK_MOVEMENT ORDER BY MOVEMENT_TIME DESC, MOVEMENT_ID DESC";
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<StockMovement> result = new ArrayList<>();
            while (rows.next()) result.add(readMovement(rows));
            return result;
        } catch (SQLException exception) {
            throw new PersistenceException("Unable to load stock movements.", exception);
        }
    }

    @Override
    public boolean hasMovements(String productId) {
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT 1 FROM STOCK_MOVEMENT WHERE PRODUCT_ID = ?")) {
            statement.setString(1, productId);
            try (ResultSet rows = statement.executeQuery()) { return rows.next(); }
        } catch (SQLException exception) {
            throw new PersistenceException("Unable to check product history.", exception);
        }
    }

    @Override
    public void insert(Connection connection, StockMovement movement) throws SQLException {
        String sql = "INSERT INTO STOCK_MOVEMENT "
                + "(MOVEMENT_ID, PRODUCT_ID, MOVEMENT_TYPE, QUANTITY, MOVEMENT_TIME, NOTE) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, movement.getMovementId());
            statement.setString(2, movement.getProductId());
            statement.setString(3, movement.getType().name());
            statement.setInt(4, movement.getQuantity());
            statement.setTimestamp(5, Timestamp.valueOf(movement.getTimestamp()));
            statement.setString(6, movement.getNote());
            statement.executeUpdate();
        }
    }

    private StockMovement readMovement(ResultSet row) throws SQLException {
        return new StockMovement(row.getString("MOVEMENT_ID"), row.getString("PRODUCT_ID"),
                StockMovement.MovementType.valueOf(row.getString("MOVEMENT_TYPE")),
                row.getInt("QUANTITY"), row.getTimestamp("MOVEMENT_TIME").toLocalDateTime(),
                row.getString("NOTE"));
    }
}
