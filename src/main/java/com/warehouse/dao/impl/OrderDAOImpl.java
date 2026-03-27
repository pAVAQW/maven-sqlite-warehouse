package com.warehouse.dao.impl;

import com.warehouse.config.DatabaseConnection;
import com.warehouse.dao.OrderDAO;
import com.warehouse.model.Order;
import com.warehouse.model.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderDAOImpl implements OrderDAO {
    private static final Logger logger = LoggerFactory.getLogger(OrderDAOImpl.class);
    private final DatabaseConnection dbConnection;

    public OrderDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    private Long getLastInsertId(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()")) {
            if (rs.next()) return rs.getLong(1);
            throw new SQLException("Failed to get last insert id");
        }
    }

    @Override
    public Order create(Order order) {
        String sql = "INSERT INTO orders (part_id, customer_name, quantity, total_price, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, order.getPartId());
            stmt.setString(2, order.getCustomerName());
            stmt.setInt(3, order.getQuantity());
            stmt.setBigDecimal(4, order.getTotalPrice());
            stmt.setString(5, order.getStatus().name());

            stmt.executeUpdate();

            order.setId(getLastInsertId(conn));
            order.setCreatedAt(java.time.LocalDateTime.now());

            logger.info("Created new order: {}", order.getId());
            return order;
        } catch (SQLException e) {
            logger.error("Error creating order: {}", e.getMessage());
            throw new RuntimeException("Failed to create order", e);
        }
    }

    // остальные методы без изменений...
    @Override
    public Optional<Order> findById(Long id) {
        String sql = "SELECT o.*, p.name as part_name FROM orders o LEFT JOIN parts p ON o.part_id = p.id WHERE o.id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return Optional.of(mapResultSetToOrder(rs));
        } catch (SQLException e) {
            logger.error("Error finding order by id: {}", e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Order> findAll() {
        String sql = "SELECT o.*, p.name as part_name FROM orders o LEFT JOIN parts p ON o.part_id = p.id ORDER BY o.id DESC";
        List<Order> orders = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) orders.add(mapResultSetToOrder(rs));
        } catch (SQLException e) {
            logger.error("Error finding all orders: {}", e.getMessage());
        }
        return orders;
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {
        String sql = "SELECT o.*, p.name as part_name FROM orders o LEFT JOIN parts p ON o.part_id = p.id WHERE o.status = ? ORDER BY o.id DESC";
        List<Order> orders = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status.name());
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) orders.add(mapResultSetToOrder(rs));
        } catch (SQLException e) {
            logger.error("Error finding orders by status: {}", e.getMessage());
        }
        return orders;
    }

    @Override
    public Order update(Order order) {
        String sql = "UPDATE orders SET part_id = ?, customer_name = ?, quantity = ?, total_price = ?, status = ? WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, order.getPartId());
            stmt.setString(2, order.getCustomerName());
            stmt.setInt(3, order.getQuantity());
            stmt.setBigDecimal(4, order.getTotalPrice());
            stmt.setString(5, order.getStatus().name());
            stmt.setLong(6, order.getId());
            stmt.executeUpdate();
            logger.info("Updated order: {}", order.getId());
            return order;
        } catch (SQLException e) {
            logger.error("Error updating order: {}", e.getMessage());
            throw new RuntimeException("Failed to update order", e);
        }
    }

    @Override
    public boolean updateStatus(Long id, OrderStatus status) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, status.name());
            stmt.setLong(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating order status: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM orders WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting order: {}", e.getMessage());
            return false;
        }
    }

    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getLong("id"));
        order.setPartId(rs.getLong("part_id"));
        order.setPartName(rs.getString("part_name"));
        order.setCustomerName(rs.getString("customer_name"));
        order.setQuantity(rs.getInt("quantity"));
        order.setTotalPrice(rs.getBigDecimal("total_price"));
        order.setStatus(OrderStatus.valueOf(rs.getString("status")));
        try {
            order.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        } catch (Exception e) {
            order.setCreatedAt(java.time.LocalDateTime.now());
        }
        return order;
    }
}