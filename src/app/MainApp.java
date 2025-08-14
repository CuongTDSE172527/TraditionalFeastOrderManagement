package app;

import business.Customers;
import business.Orders;
import business.SetMenus;
import model.Customer;
import model.Order;
import model.SetMenu;
import tools.Inputter;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Comparator;

// Main application entry point for Traditional Feast Order Management
// Handles user interaction and coordinates business logic for customers, set menus, and orders
public class MainApp {
    // Input utility for user interaction
    static Inputter in = new Inputter();
    // Manages customer data
    static Customers customers = new Customers();
    // Manages set menu data
    static SetMenus setMenus = new SetMenus();
    // Manages order data
    static Orders orders = new Orders();
    // Date formatter for event dates
    static DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Main loop: displays menu and handles user choices
     */
    public static void main(String[] args) {
        boolean running = true;
        while (running) {
            System.out.println("\n=== Traditional Feast Order Management ===");
            System.out.println("1. Register customer");
            System.out.println("2. Update customer");
            System.out.println("3. Search customer by name");
            System.out.println("4. Display feast menus");
            System.out.println("5. Place a feast order");
            System.out.println("6. Update order (menu/tables/date)");
            System.out.println("7. Save data to file");
            System.out.println("8. Display customer or order lists");
            System.out.println("9. Delete customer");
            System.out.println("10. Delete order");
            System.out.println("11. Quit");
            String choice = in.getString("Choose> ");
            switch (choice) {
                case "1": registerCustomer(); break;
                case "2": updateCustomer(); break;
                case "3": searchCustomer(); break;
                case "4": setMenus.showSortedByPrice(); break;
                case "5": placeOrder(); break;
                case "6": updateOrder(); break;
                case "7": saveAll(); break;
                case "8": displayLists(); break;
                case "9": deleteCustomer(); break;
                case "10": deleteOrder(); break;
                case "11": running = false; break;
                default: System.out.println("Invalid choice");
            }
        }
        System.out.println("Bye.");
    }

    /**
     * Registers a new customer after validating input and checking for duplicates
     */
    private static void registerCustomer() {
        System.out.println("\n-- Register Customer --");
        
        // Offer automatic ID generation
        System.out.println("Choose ID generation method:");
        System.out.println("1. Auto-generate ID");
        System.out.println("2. Manual input ID");
        String choice = in.getString("Choose (1 or 2)> ");
        
        String id;
        if ("1".equals(choice)) {
            // Auto-generate ID
            id = customers.generateNextCustomerId();
            System.out.println("Generated Customer ID: " + id);
        } else {
            // Manual input ID
            id = in.inputLoop("Customer Id (e.g. C0001)> ", "^[CcGgKk]\\d{4}$", false, null);
            if (customers.searchById(id) != null) {
                System.out.println("Customer id already exists.");
                return;
            }
        }
        
        String name = in.inputLoop("Name> ", "^.{2,25}$", false, null);
        String phone = in.inputLoop("Phone> ", "^(03|05|07|08|09)\\d{8}$", false, null);
        String email = in.inputLoop("Email> ", "^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,}$", false, null);
        Customer c = new Customer(id, name, phone, email);
        
        // Check for duplicate data
        if (customers.isDuplicateCustomer(c)) {
            String duplicateInfo = customers.getDuplicateInfo(c);
            System.out.println("Cannot add customer. Duplicate data found:");
            System.out.println(duplicateInfo);
            return;
        }
        
        customers.addNew(c);
        System.out.println("Added: " + c);
    }

    /**
     * Updates an existing customer's information
     */
    private static void updateCustomer() {
        System.out.println("\n-- Update Customer --");
        String id = in.getString("Customer Id> ");
        Customer c = customers.searchById(id);
        if (c == null) { 
            System.out.println("This customer does not exist ."); 
            return; 
        }
        String name = in.inputLoop("Name (Enter to keep) > ", "^.{2,25}$", true, c.getName());
        String phone = in.inputLoop("Phone (Enter to keep) > ", "^(03|05|07|08|09)\\d{8}$", true, c.getPhone());
        String email = in.inputLoop("Email (Enter to keep) > ", "^[\\w.-]+@[\\w.-]+\\.[A-Za-z]{2,}$", true, c.getEmail());
        
        // Create temporary customer to check for duplicates
        Customer tempCustomer = new Customer(c.getId(), name, phone, email);
        if (customers.isDuplicateCustomer(tempCustomer)) {
            String duplicateInfo = customers.getDuplicateInfo(tempCustomer);
            System.out.println("Cannot update customer. Duplicate data found:");
            System.out.println(duplicateInfo);
            return;
        }
        
        c.setName(name); 
        c.setPhone(phone); 
        c.setEmail(email);
        System.out.println("Updated: " + c);
    }

    /**
     * Searches for customers by (partial) name and displays results
     */
    private static void searchCustomer() {
        System.out.println("\n-- Search Customer --");
        String q = in.getString("Name or part of name> ");
        List<Customer> res = customers.filterByName(q);
        if (res.isEmpty()) {
            System.out.println("No one matches the search criteria!");
        } else {
            System.out.println("Matching Customers:");
            System.out.println("------------------------------------------------------------------");
            System.out.println("Code    | Customer Name        | Phone      | Email");
            System.out.println("------------------------------------------------------------------");
            res.forEach(System.out::println);
            System.out.println("------------------------------------------------------------------");
        }
    }

    /**
     * Handles placing a new feast order for a customer
     */
    private static void placeOrder() {
        System.out.println("\n-- Place Order --");
        String custId = in.getString("Customer Id> ");
        Customer cust = customers.searchById(custId);
        if (cust == null) { System.out.println("Customer not found. Register first."); return; }
        setMenus.loadFromCSV();
        setMenus.showSortedByPrice();
        String menuId = in.getString("Menu Id> ");
        Optional<SetMenu> menuOpt = setMenus.findById(menuId);
        if (!menuOpt.isPresent()) { System.out.println("Menu not found."); return; }
        SetMenu menu = menuOpt.get();
        int numTables = in.getInt("Number of tables> ");
        if (numTables <= 0) { System.out.println("Number of tables must be greater than zero"); return; }
        String dateStr = in.getString("Event date (yyyy-MM-dd)> ");
        LocalDate eventDate;
        try { eventDate = LocalDate.parse(dateStr, df); } catch (Exception e) { System.out.println("Invalid date format"); return; }
        if (!eventDate.isAfter(LocalDate.now())) { System.out.println("Event date must be in the future."); return; }

        Order o = new Order(generateOrderId(), custId, menuId, numTables, eventDate, menu.getPrice());
        if (orders.isDuplicate(o)) {
            System.out.println("Dupplicate data !");
            return;
        }
        orders.addNew(o);
        // Print detailed sample-like output
        System.out.println("----------------------------------------------------------------");
        System.out.println("Customer order information [Order ID: " + o.getOrderId() + "]");
        System.out.println("----------------------------------------------------------------");
        System.out.println(" Customer code : " + cust.getId());
        System.out.println(" Customer name : " + cust.getName());
        System.out.println(" Phone number  : " + cust.getPhone());
        System.out.println(" Email         : " + cust.getEmail());
        System.out.println("----------------------------------------------------------------");
        System.out.println(" Code of Set Menu: " + menu.getId());
        System.out.println(" Set menu name   : " + menu.getName());
        System.out.println(" Event date      : " + eventDate.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        System.out.println(" Number of tables: " + numTables);
        System.out.printf(" Price           : %,10.0f Vnd%n", menu.getPrice());
        System.out.println(" Ingredients:");
        // Ingredients may be semicolon separated in CSV; print with bullets
        String ing = menu.getIngredients();
        if (ing != null && !ing.isEmpty()) {
            String[] parts = ing.split(";");
            for (String p : parts) {
                System.out.println(" + " + p.trim());
            }
        }
        System.out.println("----------------------------------------------------------------");
        System.out.printf(" Total cost      : %,10.0f Vnd%n", o.totalCost());
        System.out.println("----------------------------------------------------------------");
    }

    /**
     * Updates an existing order (menu, tables, or date)
     */
    private static void updateOrder() {
        System.out.println("\n-- Update Order --");
        
        // First, display all orders
        orders.showAll();
        
        String id = in.getString("Enter Order ID to update> ");
        Order o = orders.searchByOrderId(id);
        if (o == null) { 
            System.out.println("This Order does not exist ."); 
            return; 
        }
        if (!o.getEventDate().isAfter(LocalDate.now())) {
            System.out.println("Cannot update an order whose event date has already occurred.");
            return;
        }
        
        // Show current order information
        System.out.println("\nCurrent order information:");
        System.out.println("Order ID: " + o.getOrderId());
        System.out.println("Customer ID: " + o.getCustomerId());
        System.out.println("Current Set Menu: " + o.getMenuId());
        System.out.println("Current Number of Tables: " + o.getNumOfTables());
        System.out.println("Current Event Date: " + o.getEventDate());
        System.out.println("Current Total Cost: " + String.format("%,.0f VND", o.totalCost()));
        System.out.println();
        
        // Update set menu
        setMenus.loadFromCSV();
        System.out.println("Current set menu: " + o.getMenuId());
        setMenus.showSortedByPrice();
        String newMenuId = in.getString("New Set Menu Id (Enter to keep)> ");
        if (newMenuId != null && !newMenuId.trim().isEmpty()) {
            Optional<SetMenu> newMenuOpt = setMenus.findById(newMenuId);
            if (!newMenuOpt.isPresent()) {
                System.out.println("Set Menu not found. Update aborted.");
                return;
            } else {
                o.setMenuId(newMenuId);
                o.setPrice(newMenuOpt.get().getPrice());
            }
        }
        // update number of tables
        String ntStr = in.getString("New number of tables (Enter to keep)> ");
        if (ntStr != null && !ntStr.trim().isEmpty()) {
            try {
                int newTables = Integer.parseInt(ntStr.trim());
                if (newTables <= 0) {
                    System.out.println("Number of tables must be greater than zero. Update aborted.");
                    return;
                }
                o.setNumOfTables(newTables);
            } catch (NumberFormatException ex) {
                System.out.println("Invalid number. Update aborted.");
                return;
            }
        }
        // update date
        String dateStr = in.getString("New event date yyyy-MM-dd (Enter to keep)> ");
        if (dateStr != null && !dateStr.trim().isEmpty()) {
            LocalDate newDate;
            try { 
                newDate = LocalDate.parse(dateStr.trim(), df); 
            } catch (Exception e) {
                System.out.println("Invalid date format. Update aborted.");
                return;
            }
            if (!newDate.isAfter(LocalDate.now())) {
                System.out.println("Event date must be in the future. Update aborted.");
                return;
            }
            // Check duplicate after potential changes: combination of customerId, menuId, date must be unique
            Order temp = new Order("TMP", o.getCustomerId(), o.getMenuId(), o.getNumOfTables(), newDate, o.getPrice());
            if (orders.isDuplicate(temp)) {
                System.out.println("Dupplicate data !");
                return;
            }
            o.setEventDate(newDate);
        }
        
        // Show updated order information
        System.out.println("\nUpdated order information:");
        System.out.println("Order ID: " + o.getOrderId());
        System.out.println("Customer ID: " + o.getCustomerId());
        System.out.println("Set Menu: " + o.getMenuId());
        System.out.println("Number of Tables: " + o.getNumOfTables());
        System.out.println("Event Date: " + o.getEventDate());
        System.out.println("Total Cost: " + String.format("%,.0f VND", o.totalCost()));
        System.out.println("Updated: " + o);
    }

    /**
     * Saves all customer and order data to files
     */
    private static void saveAll() {
        customers.save();
        orders.save();
        System.out.println("Customer data has been successfully saved to \"/src/logs/customers.dat\".");
        System.out.println("Order data has been successfully saved to \"/src/logs/feast_order_service.dat\".");
    }

    /**
     * Displays either the customer list or the order list
     */
    private static void displayLists() {
        System.out.println("\n1. Customers\n2. Orders\nChoose>");
        String c = in.getString("");
        if ("1".equals(c)) {
            customers.showAll();
        } else if ("2".equals(c)) {
            orders.showAll();
        } else {
            System.out.println("Invalid");
        }
    }

    /**
     * Deletes a customer and their associated orders
     */
    private static void deleteCustomer() {
        System.out.println("\n-- Delete Customer --");
        
        // First, display all customers
        customers.showAll();
        
        String id = in.getString("Enter Customer ID to delete> ");
        Customer customer = customers.searchById(id);
        
        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }
        
        // Show customer information
        System.out.println("\nCustomer to delete:");
        System.out.println("ID: " + customer.getId());
        System.out.println("Name: " + customer.getName());
        System.out.println("Phone: " + customer.getPhone());
        System.out.println("Email: " + customer.getEmail());
        
        // Check for associated orders
        List<Order> customerOrders = orders.getOrdersByCustomerId(id);
        if (!customerOrders.isEmpty()) {
            System.out.println("\n⚠️  WARNING: This customer has " + customerOrders.size() + " order(s):");
            for (Order order : customerOrders) {
                System.out.println("  - Order ID: " + order.getOrderId() + " | Date: " + order.getEventDate());
            }
            System.out.println("\nDeleting the customer will also delete all their orders!");
        }
        
        // Confirmation
        String confirm = in.getString("Are you sure you want to delete this customer? (yes/no)> ");
        if ("yes".equalsIgnoreCase(confirm)) {
            // Delete associated orders first
            int deletedOrders = orders.deleteOrdersByCustomerId(id);
            // Delete customer
            boolean deleted = customers.deleteById(id);
            
            if (deleted) {
                System.out.println("Customer deleted successfully.");
                if (deletedOrders > 0) {
                    System.out.println(deletedOrders + " associated order(s) also deleted.");
                }
            } else {
                System.out.println("Failed to delete customer.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    /**
     * Deletes a specific order
     */
    private static void deleteOrder() {
        System.out.println("\n-- Delete Order --");
        
        // First, display all orders
        orders.showAll();
        
        String orderId = in.getString("Enter Order ID to delete> ");
        Order order = orders.searchByOrderId(orderId);
        
        if (order == null) {
            System.out.println("Order not found.");
            return;
        }
        
        // Show order information
        System.out.println("\nOrder to delete:");
        System.out.println("Order ID: " + order.getOrderId());
        System.out.println("Customer ID: " + order.getCustomerId());
        System.out.println("Menu ID: " + order.getMenuId());
        System.out.println("Event Date: " + order.getEventDate());
        System.out.println("Number of Tables: " + order.getNumOfTables());
        System.out.println("Total Cost: " + String.format("%,.0f VND", order.totalCost()));
        
        // Check if event date has passed
        if (!order.getEventDate().isAfter(java.time.LocalDate.now())) {
            System.out.println("\n⚠️  WARNING: This order's event date has already passed!");
        }
        
        // Confirmation
        String confirm = in.getString("Are you sure you want to delete this order? (yes/no)> ");
        if ("yes".equalsIgnoreCase(confirm)) {
            boolean deleted = orders.deleteByOrderId(orderId);
            if (deleted) {
                System.out.println("Order deleted successfully.");
            } else {
                System.out.println("Failed to delete order.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    /**
     * Generates a unique order ID based on the current timestamp
     */
    private static String generateOrderId() {
        return new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
    }
}
