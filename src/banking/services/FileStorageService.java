package banking.services;

import java.io.*;

public class FileStorageService {
    
    public static void saveToFile(Object data, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(data);
        } catch (IOException e) {
            System.err.println("Error saving data to file: " + e.getMessage());
        }
    }

    public static Object loadFromFile(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            return null; // File doesn't exist yet
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading data from file: " + e.getMessage());
            return null;
        }
    }
}
