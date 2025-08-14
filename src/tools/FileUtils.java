package tools;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

// Utility class for reading and writing objects to files using serialization
public class FileUtils {
    /**
     * Reads a list of objects from a file using Java serialization
     * @param <T>
     * @param path Path to the file
     * @return List of objects, or empty list if file not found or error
     */
    public static <T> List<T> readFromFile(String path) {
        File f = new File(path);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            Object obj = ois.readObject();
            if (obj instanceof List) return (List<T>) obj;
            else return new ArrayList<>();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * Saves a list of objects to a file using Java serialization
     * @param list List of objects to save
     * @param path Path to the file
     */
    public static <T> void saveToFile(List<T> list, String path) {
        try {
            // Create directory if it doesn't exist
            File file = new File(path);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path));
            oos.writeObject(list);
            oos.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
