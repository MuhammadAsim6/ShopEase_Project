package com.example.shopease;

import android.util.Log;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SQLServerHelper {

    private static final String TAG = "SQLServerHelper";
    private static final String DB_URL = "jdbc:jtds:sqlserver://sql1server1.database.windows.net:1433;databasename=shopease;encrypt=true;ssl=request";
    private static final String DB_USER = "sqladmin@sql1server1";
    private static final String DB_PASSWORD = "Shopease15";

    public static Connection connectToSQLServer() throws SQLException {
        try {
            Class.forName("net.sourceforge.jtds.jdbc.Driver");
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (ClassNotFoundException e) {
            Log.e(TAG, "Error loading JDBC driver", e);
            throw new SQLException("Error loading JDBC driver", e);
        }
    }

    public static void registerUser(String username, String email, String password) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            Connection connection = null;
            PreparedStatement stmt = null;
            try {
                connection = connectToSQLServer();
                String passwordHash = hashPassword(password);
                String query = "INSERT INTO Users (username, email, password_hash) VALUES (?, ?, ?)";
                stmt = connection.prepareStatement(query);
                stmt.setString(1, username);
                stmt.setString(2, email);
                stmt.setString(3, passwordHash);
                stmt.executeUpdate();
            } catch (SQLException e) {
                Log.e(TAG, "Error registering user", e);
            } finally {
                try {
                    if (stmt != null) stmt.close();
                    if (connection != null) connection.close();
                } catch (SQLException e) {
                    Log.e(TAG, "Error closing resources", e);
                }
            }
        });
    }

    public static int getUserId(String username) {
        Connection connection = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            connection = connectToSQLServer();
            String query = "SELECT user_id FROM Users WHERE username = ?";
            stmt = connection.prepareStatement(query);
            stmt.setString(1, username);
            rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("user_id");
            }
        } catch (SQLException e) {
            Log.e(TAG, "Error getting user ID", e);
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (connection != null) connection.close();
            } catch (SQLException e) {
                Log.e(TAG, "Error closing resources", e);
            }
        }
        return -1;
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            Log.e(TAG, "Error hashing password", e);
            return null;
        }
    }

    public static void addOrder(int userId, int productId, int quantity, double productPrice, String shippingAddress, String orderDate) throws SQLException {
        Connection conn = null;
        PreparedStatement orderStmt = null;
        PreparedStatement orderDetailsStmt = null;
        ResultSet generatedKeys = null;
        try {
            conn = connectToSQLServer();
            conn.setAutoCommit(false); // Start transaction

            // Insert into Orders table
            String insertOrderQuery = "INSERT INTO Orders (user_id, total_amount, shipping_address, order_date) VALUES (?, ?, ?, ?)";
            orderStmt = conn.prepareStatement(insertOrderQuery, Statement.RETURN_GENERATED_KEYS);
            orderStmt.setInt(1, userId); // Use the userId
            orderStmt.setDouble(2, quantity * productPrice);
            orderStmt.setString(3, shippingAddress);
            orderStmt.setString(4, orderDate);
            orderStmt.executeUpdate();

            // Get generated order_id
            generatedKeys = orderStmt.getGeneratedKeys();
            int orderId = -1;
            if (generatedKeys.next()) {
                orderId = generatedKeys.getInt(1);
            }

            if (orderId == -1) {
                throw new SQLException("Failed to retrieve order ID.");
            }

            // Insert into OrderDetails table
            String insertOrderDetailsQuery = "INSERT INTO OrderDetails (order_id, product_id, quantity, price_at_order) VALUES (?, ?, ?, ?)";
            orderDetailsStmt = conn.prepareStatement(insertOrderDetailsQuery);
            orderDetailsStmt.setInt(1, orderId);
            orderDetailsStmt.setInt(2, productId);
            orderDetailsStmt.setInt(3, quantity);
            orderDetailsStmt.setDouble(4, productPrice);
            orderDetailsStmt.executeUpdate();

            conn.commit(); // Commit transaction

        } catch (SQLException e) {
            Log.e(TAG, "Error confirming order", e);
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback transaction on error
                } catch (SQLException ex) {
                    Log.e(TAG, "Error rolling back transaction", ex);
                }
            }
            throw e;
        } finally {
            // Close resources in the finally block
            if (generatedKeys != null) {
                try {
                    generatedKeys.close();
                } catch (SQLException e) {
                    Log.e(TAG, "Error closing ResultSet", e);
                }
            }
            if (orderStmt != null) {
                try {
                    orderStmt.close();
                } catch (SQLException e) {
                    Log.e(TAG, "Error closing PreparedStatement", e);
                }
            }
            if (orderDetailsStmt != null) {
                try {
                    orderDetailsStmt.close();
                } catch (SQLException e) {
                    Log.e(TAG, "Error closing PreparedStatement", e);
                }
            }
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Reset auto-commit
                    conn.close();
                } catch (SQLException e) {
                    Log.e(TAG, "Error closing Connection", e);
                }
            }
        }
    }
}