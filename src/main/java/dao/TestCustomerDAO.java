package dao;

import dao.CustomerDAO;
import model.Customer;

public class TestCustomerDAO {
    public static void main(String[] args) throws Exception {
        CustomerDAO dao = new CustomerDAO();

        int id = dao.register(new Customer(0, "Test User", "testuser", "fakehash123"));
        System.out.println("Registered with id: " + id);

        Customer found = dao.findByUsername("testuser");
        System.out.println("Found: " + found.getName());
    }
}