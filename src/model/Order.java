package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

// Represents a feast order placed by a customer
public class Order implements Serializable {
    // Unique order ID
    private String orderId;
    // ID of the customer who placed the order
    private String customerId;
    // ID of the set menu chosen
    private String menuId;
    // Number of tables for the event
    private int numOfTables;
    // Date of the event
    private LocalDate eventDate;
    // Price per table
    private double price;

    /**
     * Default constructor
     */
    public Order() {}

    /**
     * Constructs an order with all fields
     */
    public Order(String orderId, String customerId, String menuId, int numOfTables, LocalDate eventDate, double price){
        this.orderId=orderId; this.customerId=customerId; this.menuId=menuId;
        this.numOfTables=numOfTables; this.eventDate=eventDate; this.price=price;
    }

    // Getters and setters for all fields
    public String getOrderId(){return orderId;}
    public void setOrderId(String orderId){this.orderId=orderId;}
    public String getCustomerId(){return customerId;}
    public void setCustomerId(String customerId){this.customerId=customerId;}
    public String getMenuId(){return menuId;}
    public void setMenuId(String menuId){this.menuId=menuId;}
    public int getNumOfTables(){return numOfTables;}
    public void setNumOfTables(int numOfTables){this.numOfTables=numOfTables;}
    public LocalDate getEventDate(){return eventDate;}
    public void setEventDate(LocalDate eventDate){this.eventDate=eventDate;}
    public double getPrice(){return price;}
    public void setPrice(double price){this.price=price;}

    /**
     * Orders are considered equal if customerId, menuId, and eventDate are the same
     */
    @Override
    public boolean equals(Object o){
        if(this==o) return true;
        if(!(o instanceof Order)) return false;
        Order other = (Order)o;
        return Objects.equals(customerId, other.customerId) &&
               Objects.equals(menuId, other.menuId) &&
               Objects.equals(eventDate, other.eventDate);
    }

    /**
     * Hash code based on customerId, menuId, and eventDate
     */
    @Override
    public int hashCode(){
        return Objects.hash(customerId, menuId, eventDate);
    }

    /**
     * Calculates the total cost for the order
     */
    public double totalCost(){
        return price * numOfTables;
    }

    /**
     * Returns a formatted string representation of the order
     */
    @Override
    public String toString(){
        return String.format("%s | %s | %s | %s | %d | %,10.0f", orderId,
            eventDate.toString(), customerId, menuId, numOfTables, totalCost());
    }
}
