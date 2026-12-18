package com.inventory.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

import com.inventory.dao.BillingDAO;
import com.inventory.dao.CustomerDAO;
import com.inventory.dao.ProductDAO;
import com.inventory.model.Customer;
import com.inventory.model.Product;

public class BillingService {

    private Scanner sc;
    private BillingDAO billingDAO;
    private ProductDAO productDAO;
    private CustomerDAO customerDAO;

    public BillingService(Scanner sc) {
        this.sc = sc;
        this.billingDAO = new BillingDAO();
        this.productDAO = new ProductDAO();
        this.customerDAO = new CustomerDAO();
    }

    // Create Bill
    public void createBill() {

        System.out.print("Enter Customer ID: ");
        int customerId = Integer.parseInt(sc.nextLine());

        Customer customer = customerDAO.searchCustomer(customerId);

        if (customer == null) {
            System.out.println("Customer Not Found!");
            return;
        }

        System.out.println("Customer: " + customer.getCustomerName());

        Map<Integer, Integer> cart = new LinkedHashMap<>();

        String choice = "yes";

        do {

            System.out.print("Enter Product ID: ");
            int productId = Integer.parseInt(sc.nextLine());

            Product product = productDAO.searchProduct(productId);

            if (product == null) {
                System.out.println("Product Not Found!");
                continue;
            }

            System.out.println("Product: " + product.getProductName());
            System.out.println("Price: Rs. " + product.getPrice());
            System.out.println("Available Stock: " + product.getQuantity());

            System.out.print("Enter Quantity: ");
            int quantity = Integer.parseInt(sc.nextLine());

            if (quantity <= 0) {
                System.out.println("Invalid Quantity!");
                continue;
            }

            int alreadyAdded = cart.getOrDefault(productId, 0);

            if (alreadyAdded + quantity > product.getQuantity()) {
                System.out.println("Insufficient Stock!");
                continue;
            }

            cart.put(productId, alreadyAdded + quantity);

            System.out.println("Product Added To Cart!");

            System.out.print("Add Another Product? (yes/no): ");
            choice = sc.nextLine();

        } while (choice.equalsIgnoreCase("yes"));

        if (cart.isEmpty()) {
            System.out.println("No Products Added To Cart!");
            return;
        }

        // Send cart to DAO for database billing
        billingDAO.createBill(customerId, cart);
    }

    // Sales History
    public void viewSalesHistory() {
        billingDAO.viewSalesHistory();
    }

    // Sales Summary
    public void salesSummary() {
        billingDAO.salesSummary();
    }
}