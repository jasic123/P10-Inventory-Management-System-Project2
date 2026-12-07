package com.inventory.dao;

import com.inventory.model.Product;
import com.inventory.persistence.Database;
import com.inventory.persistence.PersistenceException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class DerbyProductDAO implements ProductDao {
    private final Database database;

    public DerbyProductDAO(Database database) { this.database = database; }

    @Override
    public List<Product> findAll() { return query("SELECT * FROM PRODUCT ORDER BY PRODUCT_ID"); }

    @Override
    public List<Product> findLowStock() {
        return query("SELECT * FROM PRODUCT WHERE QUANTITY <= SAFETY_STOCK ORDER BY PRODUCT_ID");
    }

    @Override
    public List<Product> search(String keyword) {
        String query = keyword == null ? "" : keyword.trim();
        if (query.isEmpty()) return findAll();
        String sql = "SELECT * FROM PRODUCT WHERE LOWER(PRODUCT_ID) LIKE ? "
                + "OR LOWER(NAME) LIKE ? OR LOWER(CATEGORY) LIKE ? ORDER BY PRODUCT_ID";
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            String pattern = "%" + query.toLowerCase(Locale.ROOT) + "%";
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            statement.setString(3, pattern);
            try (ResultSet rows = statement.executeQuery()) { return readProducts(rows); }
        } catch (SQLException exception) {
            throw new PersistenceException("Unable to search products.", exception);
        }
    }

    @Override
    public Optional<Product> findById(String id) {
        try (Connection connection = database.openConnection()) { return findById(connection, id); }
        catch (SQLException exception) { throw new PersistenceException("Unable to find product.", exception); }
    }

    @Override
    public Optional<Product> findById(Connection connection, String id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM PRODUCT WHERE PRODUCT_ID = ?")) {
            statement.setString(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(readProduct(rows)) : Optional.empty();
            }
        }
    }

    @Override
    public void insert(Connection connection, Product product) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO PRODUCT (PRODUCT_ID, NAME, CATEGORY, UNIT_PRICE, QUANTITY, SAFETY_STOCK) "
                        + "VALUES (?, ?, ?, ?, ?, ?)")) {
            bind(statement, product);
            statement.executeUpdate();
        }
    }

    @Override
    public void update(Product product) {
        try (Connection connection = database.openConnection()) { update(connection, product); }
        catch (SQLException exception) { throw new PersistenceException("Unable to update product.", exception); }
    }

    @Override
    public void update(Connection connection, Product product) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE PRODUCT SET NAME=?, CATEGORY=?, UNIT_PRICE=?, QUANTITY=?, SAFETY_STOCK=? "
                        + "WHERE PRODUCT_ID=?")) {
            statement.setString(1, product.getName());
            statement.setString(2, product.getCategory());
            statement.setBigDecimal(3, product.getUnitPrice());
            statement.setInt(4, product.getQuantity());
            statement.setInt(5, product.getSafetyStock());
            statement.setString(6, product.getId());
            if (statement.executeUpdate() != 1) throw new SQLException("Product no longer exists.");
        }
    }

    @Override
    public void deleteById(String id) {
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM PRODUCT WHERE PRODUCT_ID=?")) {
            statement.setString(1, id);
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new PersistenceException("Unable to delete product.", exception);
        }
    }

    private List<Product> query(String sql) {
        try (Connection connection = database.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) { return readProducts(rows); }
        catch (SQLException exception) { throw new PersistenceException("Unable to load products.", exception); }
    }

    private List<Product> readProducts(ResultSet rows) throws SQLException {
        List<Product> result = new ArrayList<>();
        while (rows.next()) result.add(readProduct(rows));
        return result;
    }

    private Product readProduct(ResultSet row) throws SQLException {
        return new Product(row.getString("PRODUCT_ID"), row.getString("NAME"),
                row.getString("CATEGORY"), row.getBigDecimal("UNIT_PRICE"),
                row.getInt("QUANTITY"), row.getInt("SAFETY_STOCK"));
    }

    private void bind(PreparedStatement statement, Product product) throws SQLException {
        statement.setString(1, product.getId());
        statement.setString(2, product.getName());
        statement.setString(3, product.getCategory());
        statement.setBigDecimal(4, product.getUnitPrice());
        statement.setInt(5, product.getQuantity());
        statement.setInt(6, product.getSafetyStock());
    }
}
