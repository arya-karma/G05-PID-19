package com.nextstop.persistence;

import com.nextstop.model.Trip;
import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class FileStorageManager {
    private static final String STORAGE_PATH = "data/nextstop_trips.dat";

    public void saveTrips(Map<String, Trip> tripMap) throws IOException {
        File file = new File(STORAGE_PATH);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(tripMap);
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Trip> loadTrips() {
        File file = new File(STORAGE_PATH);
        if (!file.exists()) {
            return new HashMap<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (Map<String, Trip>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[Notice] Initializing fresh NextStop storage: " + e.getMessage());
            return new HashMap<>();
        }
    }
}