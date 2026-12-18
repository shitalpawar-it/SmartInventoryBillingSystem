package com.inventory.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.inventory.model.Product;
import com.inventory.util.DBConnection;

public class ProductDAO {

    // Add Product
    public boolean addProduct(Product p) {

        String sql = "INSERT INTO products "
                + "(product_name, category, price, quantity, "
                + "low_stock_threshold) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getProductName());
            ps.setString(2, p.getCategory());
            ps.setDouble(3, p.getPrice());
            ps.setInt(4, p.getQuantity());
            ps.setInt(5, p.getMinStock());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return false;
        }
    }

    // View Products
    public void viewProducts() {

        String sql = "SELECT * FROM products";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n========== PRODUCT DETAILS ==========");

            boolean found = false;

            while (rs.next()) {

                found = true;

                int quantity = rs.getInt("quantity");
                int minStock = rs.getInt("low_stock_threshold");

                System.out.println("--------------------------------");
                System.out.println("Product ID: "
                        + rs.getInt("product_id"));
                System.out.println("Product Name: "
                        + rs.getString("product_name"));
                System.out.println("Category: "
                        + rs.getString("category"));
                System.out.println("Price: "
                        + rs.getDouble("price"));
                System.out.println("Quantity: " + quantity);
                System.out.println("Minimum Stock: " + minStock);

                if (quantity <= minStock) {
                    System.out.println("Stock Status: LOW STOCK");
                } else {
                    System.out.println("Stock Status: Available");
                }
            }

            if (!found) {
                System.out.println("No Products Available!");
            }

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // Search Product
    public Product searchProduct(int id) {

        String sql = "SELECT * FROM products WHERE product_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Product(
                            rs.getInt("product_id"),
                            rs.getString("product_name"),
                            rs.getString("category"),
                            rs.getDouble("price"),
                            rs.getInt("quantity"),
                            rs.getInt("low_stock_threshold")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }

        return null;
    }

    // Update Product
    public boolean updateProduct(Product p) {

        String sql = "UPDATE products SET product_name=?, "
                + "category=?, price=?, quantity=?, "
                + "low_stock_threshold=? WHERE product_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getProductName());
            ps.setString(2, p.getCategory());
            ps.setDouble(3, p.getPrice());
            ps.setInt(4, p.getQuantity());
            ps.setInt(5, p.getMinStock());
            ps.setInt(6, p.getProductId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
            return false;
        }
    }

    // Delete Product
    public boolean deleteProduct(int id) {

        String sql = "DELETE FROM products WHERE product_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Cannot delete product: " + e.getMessage());
            return false;
        }
    }

    // Low Stock Products
    public void lowStockProducts() {

        String sql = "SELECT * FROM products "
                + "WHERE quantity <= low_stock_threshold";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n========== LOW STOCK PRODUCTS ==========");

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println("Product ID: "
                        + rs.getInt("product_id"));
                System.out.println("Product Name: "
                        + rs.getString("product_name"));
                System.out.println("Available Quantity: "
                        + rs.getInt("quantity"));
                System.out.println("Minimum Stock: "
                        + rs.getInt("low_stock_threshold"));

                System.out.println("--------------------------------");
            }

            if (!found) {
                System.out.println("No Low Stock Products!");
            }

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
}