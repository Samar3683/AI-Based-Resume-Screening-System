package com.recruitment.dal.connection;

import com.recruitment.constants.ApplicationConstants;
import com.recruitment.utilities.LoggerUtil;
import org.slf4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Database Connection Manager implementing Singleton pattern
 * Thread-safe connection pool management
 */
public class DatabaseConnectionManager {
    private static final Logger logger = LoggerUtil.getLogger(DatabaseConnectionManager.class);
    private static volatile DatabaseConnectionManager instance;
    private final BlockingQueue<Connection> connectionPool;
    private final Object lock = new Object();

    private DatabaseConnectionManager() {
        this.connectionPool = new LinkedBlockingQueue<>(ApplicationConstants.DB_MAX_POOL_SIZE);
        initializeConnectionPool();
    }

    /**
     * Get singleton instance with double-checked locking
     * @return DatabaseConnectionManager instance
     */
    public static DatabaseConnectionManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnectionManager.class) {
                if (instance == null) {
                    instance = new DatabaseConnectionManager();
                }
            }
        }
        return instance;
    }

    /**
     * Initialize connection pool with configured size
     */
    private void initializeConnectionPool() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            for (int i = 0; i < ApplicationConstants.DB_MAX_POOL_SIZE; i++) {
                Connection connection = createNewConnection();
                if (connection != null) {
                    connectionPool.offer(connection);
                }
            }
            
            logger.info("Database connection pool initialized with {} connections", 
                       connectionPool.size());
            
        } catch (ClassNotFoundException e) {
            logger.error("MySQL JDBC driver not found", e);
            throw new RuntimeException("Database driver initialization failed", e);
        }
    }

    /**
     * Create new database connection
     * @return New Connection instance
     */
    private Connection createNewConnection() {
        try {
            Connection connection = DriverManager.getConnection(
                ApplicationConstants.DB_URL,
                ApplicationConstants.DB_USERNAME,
                ApplicationConstants.DB_PASSWORD
            );
            
            connection.setAutoCommit(true);
            return connection;
            
        } catch (SQLException e) {
            logger.error("Failed to create database connection", e);
            return null;
        }
    }

    /**
     * Get connection from pool
     * @return Database connection
     * @throws SQLException if connection cannot be obtained
     */
    public Connection getConnection() throws SQLException {
        try {
            Connection connection = connectionPool.poll();
            
            if (connection == null || connection.isClosed()) {
                synchronized (lock) {
                    connection = createNewConnection();
                    if (connection == null) {
                        throw new SQLException("Unable to create database connection");
                    }
                }
            }
            
            return connection;
            
        } catch (SQLException e) {
            logger.error("Failed to get database connection", e);
            throw e;
        }
    }

    /**
     * Return connection to pool
     * @param connection Connection to return
     */
    public void returnConnection(Connection connection) {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connectionPool.offer(connection);
                }
            } catch (SQLException e) {
                logger.warn("Error checking connection status", e);
            }
        }
    }

    /**
     * Close connection safely
     * @param connection Connection to close
     */
    public void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                logger.warn("Error closing connection", e);
            }
        }
    }

    /**
     * Close all connections in pool
     */
    public void closeAllConnections() {
        while (!connectionPool.isEmpty()) {
            Connection connection = connectionPool.poll();
            closeConnection(connection);
        }
        logger.info("All database connections closed");
    }
}