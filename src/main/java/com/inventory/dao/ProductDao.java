package com.inventory.dao;

import com.inventory.model.Product;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Data-access contract for product persistence.
 * Methods that accept a Connection participate in a caller-managed transaction.
 */
public interface ProductDao {

    List<Product> findAll();

    List<Product> findLowStock();

    List<Product> search(String keyword);

    Optional<Product> findById(String id);

    Optional<Product> findById(Connection connection, String id) throws SQLException;

    void insert(Connection connection, Product product) throws SQLException;

    void update(Product product);

    void update(Connection connection, Product product) throws SQLException;

    void deleteById(String id);
}
