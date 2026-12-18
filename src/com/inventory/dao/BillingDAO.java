package com.inventory.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.Map;

import com.inventory.util.DBConnection;

public class BillingDAO {

    // Create Bill
    public void createBill(int customerId,
                           Map<Integer, Integer> cart) {

        String checkCustomer =
                "SELECT customer_id FROM customers WHERE customer_id=?";

        String checkProduct =
                "SELECT price, quantity FROM products "
                + "WHERE product_id=? FOR UPDATE";

        String insertBill =
                "INSERT INTO bills (customer_id, total_amount) "
                + "VALUES (?, ?)";

        String insertItem =
                "INSERT INTO bill_items "
                + "(bill_id, product_id, quantity, unit_price, subtotal) "
                + "VALUES (?, ?, ?, ?, ?)";

        String updateStock =
                "UPDATE products SET quantity = quantity - ? "
                + "WHERE product_id=? AND quantity >= ?";

        Connection con = null;

        try {

            if (cart == null || cart.isEmpty()) {
                System.out.println("Cart is empty!");
                return;
            }

            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            // Verify customer
            try (PreparedStatement ps =
                    con.prepareStatement(checkCustomer)) {

                ps.setInt(1, customerId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        throw new SQLException("Customer not found!");
                    }
                }
            }

            double totalAmount = 0;

            // Check product and stock
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {

                int productId = entry.getKey();
                int qty = entry.getValue();

                if (qty <= 0) {
                    throw new SQLException("Invalid quantity!");
                }

                try (PreparedStatement ps =
                        con.prepareStatement(checkProduct)) {

                    ps.setInt(1, productId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Product not found: " + productId);
                        }

                        int stock = rs.getInt("quantity");
                        double price = rs.getDouble("price");

                        if (stock < qty) {
                            throw new SQLException(
                                    "Insufficient stock for Product ID: "
                                    + productId);
                        }

                        totalAmount += price * qty;
                    }
                }
            }

            // Insert main bill
            int billId;

            try (PreparedStatement ps = con.prepareStatement(
                    insertBill,
                    PreparedStatement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, customerId);
                ps.setDouble(2, totalAmount);

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (!rs.next()) {
                        throw new SQLException("Bill ID not generated!");
                    }

                    billId = rs.getInt(1);
                }
            }

            // Insert bill items and update stock
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {

                int productId = entry.getKey();
                int qty = entry.getValue();

                double price;

                try (PreparedStatement ps =
                        con.prepareStatement(checkProduct)) {

                    ps.setInt(1, productId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Product not found!");
                        }

                        price = rs.getDouble("price");
                    }
                }

                double subtotal = price * qty;

                // Insert item
                try (PreparedStatement ps =
                        con.prepareStatement(insertItem)) {

                    ps.setInt(1, billId);
                    ps.setInt(2, productId);
                    ps.setInt(3, qty);
                    ps.setDouble(4, price);
                    ps.setDouble(5, subtotal);

                    ps.executeUpdate();
                }

                // Reduce stock
                try (PreparedStatement ps =
                        con.prepareStatement(updateStock)) {

                    ps.setInt(1, qty);
                    ps.setInt(2, productId);
                    ps.setInt(3, qty);

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Stock update failed!");
                    }
                }
            }

            con.commit();

            System.out.println("\n========== BILL ==========");
            System.out.println("Bill ID: " + billId);
            System.out.println("Customer ID: " + customerId);
            System.out.println("Total Amount: Rs. " + totalAmount);
            System.out.println("Bill Generated Successfully!");

        } catch (SQLException e) {

            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    System.out.println("Rollback Error: "
                            + rollbackError.getMessage());
                }
            }

            System.out.println("Billing Failed: " + e.getMessage());

        } finally {

            if (con != null) {

                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException e) {
                    System.out.println("Connection Error: "
                            + e.getMessage());
                }
            }
        }
    }

    // Sales History
    public void viewSalesHistory() {

        String sql =
                "SELECT b.bill_id, c.customer_name, "
                + "b.bill_date, b.total_amount "
                + "FROM bills b "
                + "JOIN customers c "
                + "ON b.customer_id = c.customer_id "
                + "ORDER BY b.bill_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n========== SALES HISTORY ==========");

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println("--------------------------------");
                System.out.println("Bill ID: " + rs.getInt("bill_id"));
                System.out.println("Customer: "
                        + rs.getString("customer_name"));
                System.out.println("Date: " + rs.getTimestamp("bill_date"));
                System.out.println("Amount: Rs. "
                        + rs.getDouble("total_amount"));
            }

            if (!found) {
                System.out.println("No Sales History Available!");
            }

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // Sales Summary
    public void salesSummary() {

        String sql =
                "SELECT COUNT(*) AS total_bills, "
                + "COALESCE(SUM(total_amount), 0) AS total_sales "
                + "FROM bills";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                System.out.println("\n========== SALES SUMMARY ==========");
                System.out.println("Total Bills: "
                        + rs.getInt("total_bills"));
                System.out.println("Total Sales: Rs. "
                        + rs.getDouble("total_sales"));
            }

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}