package business;

import model.SetMenu;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

// Manages the list of available set menus, loading from CSV and providing search/display functionality
public class SetMenus {
    // List of all set menus
    private List<SetMenu> menus = new ArrayList<>();
    // Path to the CSV file containing set menu data
    private final String csvPath = "src/resources/feastMenu.csv"; // adjust if placing CSV elsewhere

    public SetMenus() { loadFromCSV(); }

    /**
     * Loads set menu data from the CSV file
     */
    public void loadFromCSV() {
        menus.clear();
        try {
            List<String> lines = Files.readAllLines(Paths.get(csvPath));
            for (String ln : lines) {
                ln = ln.trim();
                if (ln.isEmpty()) continue;
                SetMenu m = SetMenu.fromCSV(ln);
                if (m != null) menus.add(m);
            }
        } catch (IOException e) {
            System.out.println("Cannot read data from " + csvPath + ". Please check it.");
        }
    }

    /**
     * Finds a set menu by its ID (case-insensitive)
     */
    public Optional<SetMenu> findById(String id) {
        return menus.stream().filter(m -> m.getId().equalsIgnoreCase(id)).findFirst();
    }

    /**
     * Displays all set menus sorted by price
     */
    public void showSortedByPrice() {
        if (menus.isEmpty()) {
            System.out.println("Cannot read data from feastMenu.csv. Please check it.");
            return;
        }
        
        // Display header
        System.out.println("Available Set Menus (sorted by price):");
        System.out.println("--------------------------------------------------------------------------------------------------------");
        System.out.println("Code   | Menu Name                        | Price (VND) | Ingredients");
        System.out.println("--------------------------------------------------------------------------------------------------------");
        
        // Display sorted menus
        menus.stream()
                .sorted(Comparator.comparingDouble(SetMenu::getPrice))
                .forEach(System.out::println);
        
        System.out.println("--------------------------------------------------------------------------------------------------------");
    }

    /**
     * Returns all set menus
     */
    public List<SetMenu> getAll() {
        return menus;
    }
}
