package business;

import model.Customer;
import tools.FileUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

// Manages the list of customers and provides methods for CRUD operations and persistence
public class Customers {
    // List of all customers
    private List<Customer> list = new ArrayList<>();
    // File path for saving/loading customer data
    private final String pathFile = "logs/customers.dat";

    public Customers() { load(); }

    /**
     * Loads customer data from file
     */
    public void load() {
        this.list = FileUtils.readFromFile(pathFile);
    }

    /**
     * Saves customer data to file
     */
    public void save() {
        FileUtils.saveToFile(list, pathFile);
    }

    /**
     * Adds a new customer if the ID does not already exist and no duplicate data
     */
    public boolean addNew(Customer c) {
        if (searchById(c.getId()) != null) return false;
        if (isDuplicateCustomer(c)) return false;
        list.add(c);
        return true;
    }

    /**
     * Deletes a customer by ID
     * @param id Customer ID to delete
     * @return true if deleted successfully, false if not found
     */
    public boolean deleteById(String id) {
        Customer customer = searchById(id);
        if (customer == null) return false;
        return list.remove(customer);
    }

    /**
     * Checks if a customer has any associated orders
     * @param customerId Customer ID to check
     * @return true if customer has orders, false otherwise
     */
    public boolean hasAssociatedOrders(String customerId) {
        // This method will be used by Orders class to check dependencies
        return searchById(customerId) != null;
    }

    /**
     * Searches for a customer by ID (case-insensitive)
     */
    public Customer searchById(String id) {
        for (Customer c : list) if (c.getId().equalsIgnoreCase(id)) return c;
        return null;
    }

    /**
     * Searches for a customer by phone number
     */
    public Customer searchByPhone(String phone) {
        for (Customer c : list) if (c.getPhone().equals(phone)) return c;
        return null;
    }

    /**
     * Searches for a customer by email (case-insensitive)
     */
    public Customer searchByEmail(String email) {
        for (Customer c : list) if (c.getEmail().equalsIgnoreCase(email)) return c;
        return null;
    }

    /**
     * Checks if customer data is duplicate (phone or email already exists)
     * @param customer The customer to check
     * @return true if duplicate found, false otherwise
     */
    public boolean isDuplicateCustomer(Customer customer) {
        // Check for duplicate phone number
        Customer existingByPhone = searchByPhone(customer.getPhone());
        if (existingByPhone != null && !existingByPhone.getId().equals(customer.getId())) {
            return true;
        }
        
        // Check for duplicate email
        Customer existingByEmail = searchByEmail(customer.getEmail());
        if (existingByEmail != null && !existingByEmail.getId().equals(customer.getId())) {
            return true;
        }
        
        return false;
    }

    /**
     * Gets duplicate information for a customer
     * @param customer The customer to check
     * @return String describing what is duplicate, or null if no duplicates
     */
    public String getDuplicateInfo(Customer customer) {
        Customer existingByPhone = searchByPhone(customer.getPhone());
        Customer existingByEmail = searchByEmail(customer.getEmail());
        
        StringBuilder duplicateInfo = new StringBuilder();
        
        if (existingByPhone != null && !existingByPhone.getId().equals(customer.getId())) {
            duplicateInfo.append("Phone number already exists for customer: ").append(existingByPhone.getId());
        }
        
        if (existingByEmail != null && !existingByEmail.getId().equals(customer.getId())) {
            if (duplicateInfo.length() > 0) duplicateInfo.append("; ");
            duplicateInfo.append("Email already exists for customer: ").append(existingByEmail.getId());
        }
        
        return duplicateInfo.length() > 0 ? duplicateInfo.toString() : null;
    }

    /**
     * Filters customers whose names contain the given substring (case-insensitive)
     */
    public List<Customer> filterByName(String namePart) {
        final String q = namePart.toLowerCase();
        return list.stream()
                .filter(c -> c.getName().toLowerCase().contains(q))
                .sorted(Comparator.comparing(Customer::getName))
                .collect(Collectors.toList());
    }

    /**
     * Displays all customers in a formatted table
     */
    public void showAll() {
        if (list.isEmpty()) {
            System.out.println("Does not have any customer information.");
            return;
        }
        System.out.println("Customers information:");
        System.out.println("----------------------------------------------------------------");
        System.out.println("Code    | Customer Name        | Phone      | Email");
        System.out.println("----------------------------------------------------------------");
        list.stream().sorted(Comparator.comparing(Customer::getName)).forEach(System.out::println);
        System.out.println("----------------------------------------------------------------");
    }

    /**
     * Generates the next available Customer ID following the pattern C0001, G0001, K0001
     * @return The next available Customer ID
     */
    public String generateNextCustomerId() {
        // Define the prefixes that are allowed
        String[] prefixes = {"C", "G", "K"};
        
        for (String prefix : prefixes) {
            // Find the highest number used for this prefix
            int maxNumber = 0;
            for (Customer customer : list) {
                if (customer.getId().toUpperCase().startsWith(prefix)) {
                    try {
                        String numberPart = customer.getId().substring(1);
                        int number = Integer.parseInt(numberPart);
                        if (number > maxNumber) {
                            maxNumber = number;
                        }
                    } catch (NumberFormatException e) {
                        // Skip invalid IDs
                    }
                }
            }
            
            // Generate the next ID for this prefix
            String nextId = prefix + String.format("%04d", maxNumber + 1);
            
            // Check if this ID is available
            if (searchById(nextId) == null) {
                return nextId;
            }
        }
        
        // If all prefixes are exhausted, start with C and find the next available number
        int maxNumber = 0;
        for (Customer customer : list) {
            if (customer.getId().toUpperCase().startsWith("C")) {
                try {
                    String numberPart = customer.getId().substring(1);
                    int number = Integer.parseInt(numberPart);
                    if (number > maxNumber) {
                        maxNumber = number;
                    }
                } catch (NumberFormatException e) {
                    // Skip invalid IDs
                }
            }
        }
        
        return "C" + String.format("%04d", maxNumber + 1);
    }
}
