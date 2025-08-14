package business;

import model.Order;
import tools.FileUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

// Manages the set of orders, including adding, searching, checking duplicates, and persistence
public class Orders {
    // Set of all orders (unique by customerId, menuId, eventDate)
    private Set<Order> set = new HashSet<>();
    // File path for saving/loading order data
    private final String pathFile = "logs/feast_order_service.dat";

    public Orders() { load(); }

    /**
     * Loads order data from file
     */
    public void load() {
        List<Order> items = FileUtils.readFromFile(pathFile);
        if (items != null) set = new HashSet<>(items);
    }

    /**
     * Saves order data to file
     */
    public void save() {
        List<Order> items = new ArrayList<>(set);
        FileUtils.saveToFile(items, pathFile);
    }

    /**
     * Checks if an order is a duplicate (same customer, menu, and date, but different orderId)
     */
    public boolean isDuplicate(Order o) {
        // treat duplicate based on customerId + menuId + eventDate, but ignore same orderId (when updating keep same)
        for (Order existing : set) {
            if (existing.getCustomerId().equals(o.getCustomerId())
                    && existing.getMenuId().equals(o.getMenuId())
                    && existing.getEventDate().equals(o.getEventDate())
                    && !existing.getOrderId().equals(o.getOrderId())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adds a new order if not a duplicate
     */
    public boolean addNew(Order o) {
        if (isDuplicate(o)) return false;
        return set.add(o);
    }

    /**
     * Deletes an order by order ID
     * @param orderId Order ID to delete
     * @return true if deleted successfully, false if not found
     */
    public boolean deleteByOrderId(String orderId) {
        Order order = searchByOrderId(orderId);
        if (order == null) return false;
        return set.remove(order);
    }

    /**
     * Gets all orders for a specific customer
     * @param customerId Customer ID to search for
     * @return List of orders for the customer
     */
    public List<Order> getOrdersByCustomerId(String customerId) {
        return set.stream()
                .filter(order -> order.getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }

    /**
     * Checks if a customer has any orders
     * @param customerId Customer ID to check
     * @return true if customer has orders, false otherwise
     */
    public boolean hasOrdersForCustomer(String customerId) {
        return set.stream().anyMatch(order -> order.getCustomerId().equals(customerId));
    }

    /**
     * Deletes all orders for a specific customer
     * @param customerId Customer ID whose orders should be deleted
     * @return number of orders deleted
     */
    public int deleteOrdersByCustomerId(String customerId) {
        List<Order> ordersToDelete = getOrdersByCustomerId(customerId);
        set.removeAll(ordersToDelete);
        return ordersToDelete.size();
    }

    /**
     * Searches for an order by its order ID
     */
    public Order searchByOrderId(String id) {
        for (Order o : set) if (o.getOrderId().equals(id)) return o;
        return null;
    }

    /**
     * Displays all orders in a formatted table, sorted by event date
     */
    public void showAll() {
        if (set.isEmpty()) {
            System.out.println("No data in the system.");
            return;
        }
        System.out.println("-------------------------------------------------------------------------------------");
        System.out.println("ID |       Event date |   Customer ID|    Set Menu|     Price|    Tables|        Cost");
        System.out.println("-------------------------------------------------------------------------------------");
        List<Order> sorted = set.stream().sorted((a,b)->a.getEventDate().compareTo(b.getEventDate())).collect(Collectors.toList());
        for (Order o : sorted) {
            System.out.printf("%-6s | %s | %-9s | %-7s | %,8.0f | %6d | %,12.0f%n",
                    o.getOrderId(),
                    o.getEventDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                    o.getCustomerId(),
                    o.getMenuId(),
                    o.getPrice(),
                    o.getNumOfTables(),
                    o.totalCost());
        }
        System.out.println("-------------------------------------------------------------------------------------");
    }

    /**
     * Returns all orders sorted by event date
     */
    public List<Order> getAllSorted() {
        return set.stream().sorted((a,b)->a.getEventDate().compareTo(b.getEventDate())).collect(Collectors.toList());
    }
}
