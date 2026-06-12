package Main;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataStore {
    private static DataStore instance;
    private final Map<String, Object> store;

    private DataStore() {
        store = new HashMap<>();
        store.put("countries", new ArrayList<Map<String, Object>>());
        store.put("species", new ArrayList<Map<String, Object>>());
        store.put("people", new ArrayList<Map<String, Object>>());
        store.put("historicalEvents", new ArrayList<Map<String, Object>>());
        store.put("resources", new ArrayList<Map<String, Object>>());
        store.put("abilities", new ArrayList<Map<String, Object>>());
        store.put("cities", new ArrayList<Map<String, Object>>());
        store.put("naturalLandmarks", new ArrayList<Map<String, Object>>());
        store.put("manMadeLandmarks", new ArrayList<Map<String, Object>>());
    }

    public static synchronized DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getList(String key) {
        return (List<Map<String, Object>>) store.get(key);
    }

    public void addEntity(String key, Map<String, Object> entity) {
        getList(key).add(entity);
    }
}