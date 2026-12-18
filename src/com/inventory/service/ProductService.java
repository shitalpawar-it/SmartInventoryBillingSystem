package com.inventory.service;

import java.util.Scanner;

import com.inventory.dao.ProductDAO;
import com.inventory.model.Product;

public class ProductService {

    private ProductDAO productDAO;
    private Scanner sc;

    public ProductService(Scanner sc) {
        this.sc = sc;
        this.productDAO = new ProductDAO();
    }

    // Add Product
    public void addProduct() {

        System.out.print("Enter Product Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Category: ");
        String category = sc.nextLine();

        System.out.print("Enter Price: ");
        double price = Double.parseDouble(sc.nextLine());

        System.out.print("Enter Quantity: ");
        int quantity = Integer.parseInt(sc.nextLine());

        System.out.print("Enter Minimum Stock: ");
        int minStock = Integer.parseInt(sc.nextLine());

        if (name.trim().isEmpty() || category.trim().isEmpty()
                || price <= 0 || quantity < 0 || minStock < 0) {

            System.out.println("Invalid Product Details!");
            return;
        }

        Product p = new Product(
                0, name, category, price, quantity, minStock);

        if (productDAO.addProduct(p)) {
            System.out.println("Product Added Successfully!");
        } else {
            System.out.println("Product Could Not Be Added!");
        }
    }

    // View Products
    public void viewProducts() {
        productDAO.viewProducts();
    }

    // Search Product
    public void searchProduct() {

        System.out.print("Enter Product ID: ");
        int id = Integer.parseInt(sc.nextLine());

        Product p = productDAO.searchProduct(id);

        if (p == null) {
            System.out.println("Product Not Found!");
            return;
        }

        System.out.println("\n========== PRODUCT DETAILS ==========");
        System.out.println("Product ID: " + p.getProductId());
        System.out.println("Product Name: " + p.getProductName());
        System.out.println("Category: " + p.getCategory());
        System.out.println("Price: " + p.getPrice());
        System.out.println("Quantity: " + p.getQuantity());
        System.out.println("Minimum Stock: " + p.getMinStock());
    }

    // Update Product
    public void updateProduct() {

        System.out.print("Enter Product ID to Update: ");
        int id = Integer.parseInt(sc.nextLine());

        Product existingProduct = productDAO.searchProduct(id);

        if (existingProduct == null) {
            System.out.println("Product Not Found!");
            return;
        }

        System.out.print("Enter New Product Name: ");
        String name = sc.nextLine();

        System.out.print("Enter New Category: ");
        String category = sc.nextLine();

        System.out.print("Enter New Price: ");
        double price = Double.parseDouble(sc.nextLine());

        System.out.print("Enter New Quantity: ");
        int quantity = Integer.parseInt(sc.nextLine());

        System.out.print("Enter New Minimum Stock: ");
        int minStock = Integer.parseInt(sc.nextLine());

        if (name.trim().isEmpty() || category.trim().isEmpty()
                || price <= 0 || quantity < 0 || minStock < 0) {

            System.out.println("Invalid Product Details!");
            return;
        }

        Product p = new Product(
                id, name, category, price, quantity, minStock);

        if (productDAO.updateProduct(p)) {
            System.out.println("Product Updated Successfully!");
        } else {
            System.out.println("Product Update Failed!");
        }
    }

    // Delete Product
    public void deleteProduct() {

        System.out.print("Enter Product ID to Delete: ");
        int id = Integer.parseInt(sc.nextLine());

        Product p = productDAO.searchProduct(id);

        if (p == null) {
            System.out.println("Product Not Found!");
            return;
        }

        System.out.print("Are you sure? (yes/no): ");
        String confirm = sc.nextLine();

        if (confirm.equalsIgnoreCase("yes")) {

            if (productDAO.deleteProduct(id)) {
                System.out.println("Product Deleted Successfully!");
            } else {
                System.out.println(
                        "Product could not be deleted. "
                        + "It may be used in an existing bill.");
            }

        } else {
            System.out.println("Delete Cancelled!");
        }
    }

    // Low Stock Report
    public void lowStockProducts() {
        productDAO.lowStockProducts();
    }
}