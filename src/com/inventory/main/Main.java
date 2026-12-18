package com.inventory.main;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

import com.inventory.service.ProductService;
import com.inventory.service.CustomerService;
import com.inventory.service.BillingService;
import com.inventory.util.DBConnection;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        ProductService productService = new ProductService(sc);
        CustomerService customerService = new CustomerService(sc);
        BillingService billingService = new BillingService(sc);

        // Test Database Connection
        try (Connection con = DBConnection.getConnection()) {

            System.out.println("==================================");
            System.out.println(" DATABASE CONNECTED SUCCESSFULLY ");
            System.out.println("==================================");

        } catch (SQLException e) {

            System.out.println("Database Connection Failed!");
            System.out.println(e.getMessage());

            sc.close();
            return;
        }

        int choice = -1;

        do {

            System.out.println("\n========================================");
            System.out.println(" SMART INVENTORY AND BILLING MANAGEMENT ");
            System.out.println("========================================");

            System.out.println("1. Add Product");
            System.out.println("2. View Products");
            System.out.println("3. Search Product");
            System.out.println("4. Update Product");
            System.out.println("5. Delete Product");
            System.out.println("6. Low Stock Report");

            System.out.println("----------------------------------------");

            System.out.println("7. Add Customer");
            System.out.println("8. View Customers");
            System.out.println("9. Search Customer");

            System.out.println("----------------------------------------");

            System.out.println("10. Create Bill");
            System.out.println("11. Sales History");
            System.out.println("12. Sales Summary");

            System.out.println("----------------------------------------");

            System.out.println("0. Exit");

            System.out.print("\nEnter Your Choice: ");

            try {

                choice = Integer.parseInt(sc.nextLine());

                switch (choice) {

                    case 1:
                        productService.addProduct();
                        break;

                    case 2:
                        productService.viewProducts();
                        break;

                    case 3:
                        productService.searchProduct();
                        break;

                    case 4:
                        productService.updateProduct();
                        break;

                    case 5:
                        productService.deleteProduct();
                        break;

                    case 6:
                        productService.lowStockProducts();
                        break;

                    case 7:
                        customerService.addCustomer();
                        break;

                    case 8:
                        customerService.viewCustomers();
                        break;

                    case 9:
                        customerService.searchCustomer();
                        break;

                    case 10:
                        billingService.createBill();
                        break;

                    case 11:
                        billingService.viewSalesHistory();
                        break;

                    case 12:
                        billingService.salesSummary();
                        break;

                    case 0:
                        System.out.println(
                                "Thank You For Using Our System!");
                        break;

                    default:
                        System.out.println("Invalid Choice!");
                }

            } catch (NumberFormatException e) {

                System.out.println("Please Enter A Valid Number!");

            }
            catch (Exception e) {

                System.out.println("Error: " + e.getMessage());
            }

        } while (choice != 0);

        sc.close();
    }
}