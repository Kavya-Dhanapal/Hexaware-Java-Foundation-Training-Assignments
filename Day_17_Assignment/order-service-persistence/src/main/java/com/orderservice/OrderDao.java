package com.orderservice;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Beginner-friendly DAO for Order CRUD, Stored Procedure calls with Rollback,
 * View mapping, and SQL Injection protection.
 */
public class OrderDao {

    // Task 1: CREATE using PreparedStatement and try-with-resources
    public int create(String customerName, int productId, int quantity, double totalAmount) throws SQLException {
        String sql = "INSERT INTO orders (customer_name, product_id, quantity, total_amount, status) VALUES (?, ?, ?, ?, 'PLACED')";
        try (Connection conn = DbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, customerName);
            ps.setInt(2, productId);
            ps.setInt(3, quantity);
            ps.setDouble(4, totalAmount);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    // Task 1: READ by ID using PreparedStatement
    public Optional<Order> findById(int orderId) throws SQLException {
        String sql = "SELECT order_id, customer_name, product_id, quantity, total_amount, status FROM orders WHERE order_id = ?";
        try (Connection conn = DbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapOrder(rs));
                }
            }
        }
        return Optional.empty();
    }

    // Task 1: UPDATE status using PreparedStatement
    public boolean updateStatus(int orderId, String newStatus) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        try (Connection conn = DbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    // Task 1: DELETE using PreparedStatement
    public boolean delete(int orderId) throws SQLException {
        String sql = "DELETE FROM orders WHERE order_id = ?";
        try (Connection conn = DbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    // Task 1: LIST all orders using PreparedStatement
    public List<Order> list() throws SQLException {
        String sql = "SELECT order_id, customer_name, product_id, quantity, total_amount, status FROM orders ORDER BY order_id";
        List<Order> results = new ArrayList<>();
        try (Connection conn = DbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(mapOrder(rs));
            }
        }
        return results;
    }

    // Task 2: Call sp_place_order with CallableStatement (IN & OUT params) + explicit transaction rollback
    public int placeOrderWithStoredProc(String customerName, int productId, int quantity) throws SQLException {
        String callSql = "{CALL sp_place_order(?, ?, ?, ?, ?)}";
        try (Connection conn = DbConfig.getConnection()) {
            conn.setAutoCommit(false); // Start manual transaction
            try (CallableStatement cs = conn.prepareCall(callSql)) {
                // IN parameters
                cs.setString(1, customerName);
                cs.setInt(2, productId);
                cs.setInt(3, quantity);

                // OUT parameters
                cs.registerOutParameter(4, Types.INTEGER);
                cs.registerOutParameter(5, Types.VARCHAR);

                cs.execute();

                int generatedOrderId = cs.getInt(4);
                String message = cs.getString(5);
                conn.commit(); // Commit when stock is sufficient
                System.out.println("  [COMMIT] " + message);
                return generatedOrderId;
            } catch (SQLException ex) {
                conn.rollback(); // Roll back transaction when stock is insufficient
                System.out.println("  [ROLLBACK] Transaction rolled back for " + customerName + " -> Reason: " + ex.getMessage());
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Task 3 (Vulnerable): Statement built by string concatenation
    public List<Order> findByCustomerUnsafe(String customerInput) throws SQLException {
        String unsafeSql = "SELECT order_id, customer_name, product_id, quantity, total_amount, status "
                + "FROM orders WHERE customer_name = '" + customerInput + "'";
        List<Order> results = new ArrayList<>();
        try (Connection conn = DbConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(unsafeSql)) {
            while (rs.next()) {
                results.add(mapOrder(rs));
            }
        }
        return results;
    }

    // Task 3 (Safe): PreparedStatement treats user input strictly as data, never executable SQL
    public List<Order> findByCustomerSafe(String customerInput) throws SQLException {
        String safeSql = "SELECT order_id, customer_name, product_id, quantity, total_amount, status "
                + "FROM orders WHERE customer_name = ?";
        List<Order> results = new ArrayList<>();
        try (Connection conn = DbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(safeSql)) {
            ps.setString(1, customerInput);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapOrder(rs));
                }
            }
        }
        return results;
    }

    // Task 4: Read from vw_order_summary view and map rows to OrderSummary records
    public List<OrderSummary> getOrderSummaries() throws SQLException {
        String sql = "SELECT order_id, customer_name, product_name, quantity, total_amount, status "
                + "FROM vw_order_summary ORDER BY order_id";
        List<OrderSummary> summaries = new ArrayList<>();
        try (Connection conn = DbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                summaries.add(new OrderSummary(
                        rs.getInt("order_id"),
                        rs.getString("customer_name"),
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("total_amount"),
                        rs.getString("status")
                ));
            }
        }
        return summaries;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        return new Order(
                rs.getInt("order_id"),
                rs.getString("customer_name"),
                rs.getInt("product_id"),
                rs.getInt("quantity"),
                rs.getDouble("total_amount"),
                rs.getString("status")
        );
    }
}
