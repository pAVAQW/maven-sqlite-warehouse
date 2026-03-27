package com.warehouse.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    private static DatabaseConnection instance;
    private String url;

    private DatabaseConnection() {
        ensureLogDirectoryExists();
        loadProperties();
        initializeDatabase(); // Автоматически создает таблицы
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    private void loadProperties() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("database.properties")) {
            if (input == null) {
                throw new RuntimeException("database.properties not found");
            }
            props.load(input);

            url = props.getProperty("db.url");
            String driver = props.getProperty("db.driver");

            Class.forName(driver);
            logger.info("SQLite database initialized. File: {}", url);
        } catch (Exception e) {
            logger.error("Failed to load database properties: {}", e.getMessage());
            throw new RuntimeException("Failed to load database configuration", e);
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }

    // Автоматическое создание таблиц при запуске
    private void initializeDatabase() {
        String createPartsTable = """
            CREATE TABLE IF NOT EXISTS parts (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name VARCHAR(100) NOT NULL,
                article_number VARCHAR(50) UNIQUE NOT NULL,
                quantity INTEGER NOT NULL DEFAULT 0,
                price DECIMAL(10, 2) NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """;

        String createOrdersTable = """
            CREATE TABLE IF NOT EXISTS orders (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                part_id INTEGER NOT NULL,
                customer_name VARCHAR(100) NOT NULL,
                quantity INTEGER NOT NULL,
                total_price DECIMAL(10, 2) NOT NULL,
                status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (part_id) REFERENCES parts(id) ON DELETE RESTRICT
            )
        """;

        String createOrdersIndex = "CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status)";
        String createPartsIndex = "CREATE INDEX IF NOT EXISTS idx_parts_name ON parts(name)";

        try (Connection conn = getConnection();
             var stmt1 = conn.createStatement();
             var stmt2 = conn.createStatement();
             var stmt3 = conn.createStatement();
             var stmt4 = conn.createStatement()) {

            stmt1.execute(createPartsTable);
            stmt2.execute(createOrdersTable);
            stmt3.execute(createOrdersIndex);
            stmt4.execute(createPartsIndex);

            logger.info("Database tables created successfully");
        } catch (SQLException e) {
            logger.error("Failed to create tables: {}", e.getMessage());
        }
    }

    // Добавь этот метод куда-нибудь, например в DatabaseConnection
    private void ensureLogDirectoryExists() {
        File logDir = new File("logs");
        if (!logDir.exists()) {
            boolean created = logDir.mkdirs();
            if (created) {
                logger.info("Created logs directory");
            }
        }
    }
}