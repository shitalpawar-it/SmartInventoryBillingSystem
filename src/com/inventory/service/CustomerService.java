package com.inventory.service;

import java.util.Scanner;

import com.inventory.dao.CustomerDAO;
import com.inventory.model.Customer;

public class CustomerService {

    private CustomerDAO customerDAO;
    private Scanner sc;

    public CustomerService(Scanner sc) {
        this.sc = sc;
        this.customerDAO = new CustomerDAO();
    }

    // Add Customer
    public void addCustomer() {

        System.out.print("Enter Customer Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Phone Number: ");
        String phone = sc.nextLine();

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        if (name.trim().isEmpty()
                || phone.trim().isEmpty()
                || email.trim().isEmpty()) {

            System.out.println("Customer Details Cannot Be Empty!");
            return;
        }

        Customer customer = new Customer(name, phone, email);

        if (customerDAO.addCustomer(customer)) {
            System.out.println("Customer Added Successfully!");
        } else {
            System.out.println("Customer Could Not Be Added!");
        }
    }

    // View Customers
    public void viewCustomers() {
        customerDAO.viewCustomers();
    }

    // Search Customer
    public void searchCustomer() {

        System.out.print("Enter Customer ID: ");
        int id = Integer.parseInt(sc.nextLine());

        Customer c = customerDAO.searchCustomer(id);

        if (c == null) {
            System.out.println("Customer Not Found!");
            return;
        }

        System.out.println("\n========== CUSTOMER DETAILS ==========");
        System.out.println("Customer ID: " + c.getCustomerId());
        System.out.println("Customer Name: " + c.getCustomerName());
        System.out.println("Phone: " + c.getPhone());
        System.out.println("Email: " + c.getEmail());
    }
}