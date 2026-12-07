package com.inventory.dao;

import com.inventory.model.StockMovement;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Data-access contract for stock movement persistence.
 * Transaction-aware methods accept the connection owned by the service layer.
 */
public interface StockMovementDao {

    List<StockMovement> findAllNewestFirst();

    boolean hasMovements(String productId);

    void insert(Connection connection, StockMovement movement) throws SQLException;
}
