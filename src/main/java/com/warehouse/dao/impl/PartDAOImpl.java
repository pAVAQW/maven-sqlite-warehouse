package com.warehouse.dao.impl;

import com.warehouse.config.DatabaseConnection;
import com.warehouse.dao.PartDAO;
import com.warehouse.model.Part;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PartDAOImpl implements PartDAO {
    private static final Logger logger = LoggerFactory.getLogger(PartDAOImpl.class);
    private final DatabaseConnection dbConnection;

    public PartDAOImpl() {
        this.dbConnection = DatabaseConnection.getInstance();
    }

    // Вспомогательный метод для получения последнего ID
    private Long getLastInsertId(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()")) {
            if (rs.next()) {
                return rs.getLong(1);
            }
            throw new SQLException("Failed to get last insert id");
        }
    }

    @Override
    public Part create(Part part) {
        String sql = "INSERT INTO parts (name, article_number, quantity, price) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, part.getName());
            stmt.setString(2, part.getArticleNumber());
            stmt.setInt(3, part.getQuantity());
            stmt.setBigDecimal(4, part.getPrice());

            stmt.executeUpdate();

            // Получаем ID через last_insert_rowid()
            part.setId(getLastInsertId(conn));
            part.setCreatedAt(java.time.LocalDateTime.now());

            logger.info("Created new part: {}", part.getArticleNumber());
            return part;
        } catch (SQLException e) {
            logger.error("Error creating part: {}", e.getMessage());
            throw new RuntimeException("Failed to create part", e);
        }
    }

    @Override
    public Optional<Part> findById(Long id) {
        String sql = "SELECT * FROM parts WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return Optional.of(mapResultSetToPart(rs));
        } catch (SQLException e) {
            logger.error("Error finding part by id: {}", e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<Part> findAll() {
        String sql = "SELECT * FROM parts ORDER BY id";
        List<Part> parts = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) parts.add(mapResultSetToPart(rs));
        } catch (SQLException e) {
            logger.error("Error finding all parts: {}", e.getMessage());
        }
        return parts;
    }

    @Override
    public List<Part> searchByName(String name) {
        String sql = "SELECT * FROM parts WHERE UPPER(name) LIKE UPPER(?) ORDER BY name";
        List<Part> parts = new ArrayList<>();
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + name + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) parts.add(mapResultSetToPart(rs));
        } catch (SQLException e) {
            logger.error("Error searching parts by name: {}", e.getMessage());
        }
        return parts;
    }

    @Override
    public Part update(Part part) {
        String sql = "UPDATE parts SET name = ?, article_number = ?, quantity = ?, price = ? WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, part.getName());
            stmt.setString(2, part.getArticleNumber());
            stmt.setInt(3, part.getQuantity());
            stmt.setBigDecimal(4, part.getPrice());
            stmt.setLong(5, part.getId());
            stmt.executeUpdate();
            logger.info("Updated part: {}", part.getId());
            return part;
        } catch (SQLException e) {
            logger.error("Error updating part: {}", e.getMessage());
            throw new RuntimeException("Failed to update part", e);
        }
    }

    @Override
    public boolean delete(Long id) {
        String sql = "DELETE FROM parts WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error deleting part: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateQuantity(Long id, int quantity) {
        String sql = "UPDATE parts SET quantity = ? WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, quantity);
            stmt.setLong(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error updating quantity: {}", e.getMessage());
            return false;
        }
    }

    @Override
    public boolean checkAvailability(Long id, int requestedQuantity) {
        String sql = "SELECT quantity FROM parts WHERE id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt("quantity") >= requestedQuantity;
        } catch (SQLException e) {
            logger.error("Error checking availability: {}", e.getMessage());
        }
        return false;
    }

    private Part mapResultSetToPart(ResultSet rs) throws SQLException {
        Part part = new Part();
        part.setId(rs.getLong("id"));
        part.setName(rs.getString("name"));
        part.setArticleNumber(rs.getString("article_number"));
        part.setQuantity(rs.getInt("quantity"));
        part.setPrice(rs.getBigDecimal("price"));
        try {
            part.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        } catch (Exception e) {
            part.setCreatedAt(java.time.LocalDateTime.now());
        }
        return part;
    }
}