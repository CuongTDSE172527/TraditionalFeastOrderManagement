package model;

// Represents a set menu available for feast orders
public class SetMenu {
    // Unique set menu ID
    private String id;
    // Name of the set menu
    private String name;
    // Price per table
    private double price;
    // Ingredients included in the set menu
    private String ingredients;

    /**
     * Default constructor
     */
    public SetMenu() {}

    /**
     * Constructs a set menu with all fields
     */
    public SetMenu(String id, String name, double price, String ingredients) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.ingredients = ingredients;
    }

    // Getters and setters for all fields
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getIngredients() { return ingredients; }
    public void setIngredients(String ingredients) { this.ingredients = ingredients; }

    /**
     * Parses a SetMenu object from a CSV line
     */
    public static SetMenu fromCSV(String csvLine) {
        // Split into max 4 parts so ingredients can contain commas
        String[] parts = csvLine.split(",", 4);
        if (parts.length < 4) return null;
        String id = parts[0].trim();
        String name = parts[1].trim();
        double price = 0.0;
        try { price = Double.parseDouble(parts[2].trim()); } catch (NumberFormatException ex) { price = 0.0; }
        String ingredients = parts[3].trim();
        return new SetMenu(id, name, price, ingredients);
    }

    /**
     * Returns a formatted string representation of the set menu
     */
    @Override
    public String toString() {
        return String.format("%-6s | %-30s | %,10.0f VND | %s", id, name, price, ingredients);
    }
}
