package com.warehouse.service;

import com.warehouse.config.DatabaseConnection;
import com.warehouse.dao.OrderDAO;
import com.warehouse.dao.PartDAO;
import com.warehouse.dao.impl.OrderDAOImpl;
import com.warehouse.dao.impl.PartDAOImpl;
import com.warehouse.model.Order;
import com.warehouse.model.OrderStatus;
import com.warehouse.model.Part;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;
import java.util.Optional;

public class OrderService {
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
    private final OrderDAO orderDAO;
    private final PartDAO partDAO;
    private final DatabaseConnection dbConnection;

    public OrderService() {
        this.orderDAO = new OrderDAOImpl();
        this.partDAO = new PartDAOImpl();
        this.dbConnection = DatabaseConnection.getInstance();
    }

    public Order createOrderWithTransaction(Long partId, String customerName, int quantity) throws SQLException {
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            conn.setAutoCommit(false);

            Optional<Part> partOpt = partDAO.findById(partId);
            if (partOpt.isEmpty()) throw new RuntimeException("Запчасть не найдена");
            Part part = partOpt.get();
            if (part.getQuantity() < quantity) throw new RuntimeException("Недостаточно запчастей. Доступно: " + part.getQuantity());

            BigDecimal totalPrice = part.getPrice().multiply(BigDecimal.valueOf(quantity));
            Order order = new Order(partId, customerName, quantity, totalPrice);
            Order createdOrder = createOrderWithConnection(conn, order);

            int newQuantity = part.getQuantity() - quantity;
            updateQuantityWithConnection(conn, partId, newQuantity);

            conn.commit();
            logger.info("Order created with transaction. Order ID: {}", createdOrder.getId());
            return createdOrder;
        } catch (SQLException | RuntimeException e) {
            if (conn != null) try { conn.rollback(); } catch (SQLException ex) { logger.error("Rollback failed", ex); }
            throw e;
        } finally {
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { logger.error("Error closing connection", e); }
        }
    }

    // В OrderService.java метод createOrderWithConnection тоже нужно исправить
    private Order createOrderWithConnection(Connection conn, Order order) throws SQLException {
        String sql = "INSERT INTO orders (part_id, customer_name, quantity, total_price, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, order.getPartId());
            stmt.setString(2, order.getCustomerName());
            stmt.setInt(3, order.getQuantity());
            stmt.setBigDecimal(4, order.getTotalPrice());
            stmt.setString(5, order.getStatus().name());
            stmt.executeUpdate();

            // Получаем ID через last_insert_rowid()
            try (Statement idStmt = conn.createStatement();
                 ResultSet rs = idStmt.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    order.setId(rs.getLong(1));
                }
            }
            return order;
        }
    }

    private void updateQuantityWithConnection(Connection conn, Long partId, int quantity) throws SQLException {
        String sql = "UPDATE parts SET quantity = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, quantity);
            stmt.setLong(2, partId);
            stmt.executeUpdate();
        }
    }

    public List<Order> getAllOrders() { return orderDAO.findAll(); }
    public List<Order> getOrdersByStatus(OrderStatus status) { return orderDAO.findByStatus(status); }
    public Optional<Order> getOrderById(Long id) { return orderDAO.findById(id); }
    public boolean updateOrderStatus(Long id, OrderStatus status) { return orderDAO.updateStatus(id, status); }
    public boolean deleteOrder(Long id) { return orderDAO.delete(id); }
}