package model;

import java.io.Serializable;

// Represents a customer in the feast order management system
public class Customer implements Serializable {
    // Unique customer ID
    private String id;
    // Customer's full name
    private String name;
    // Customer's phone number
    private String phone;
    // Customer's email address
    private String email;

    /**
     * Default constructor
     */
    public Customer() {}

    /**
     * Constructs a customer with all fields
     */
    public Customer(String id, String name, String phone, String email) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    // Getters and setters for all fields
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    /**
     * Returns a formatted string representation of the customer
     */
    @Override
    public String toString() {
        return String.format("%-6s | %-20s | %-10s | %s", id, name, phone, email);
    }
}
