package com.vrs.dao;
import com.vrs.models.Vehicle;
import java.util.*;
import java.util.stream.Collectors;

public class VehicleDAO {
    private static final Map<String,Vehicle> store = new LinkedHashMap<>();
    public void   save(Vehicle v)       { store.put(v.getVehicleId(), v); }
    public Vehicle findById(String id)  { return store.get(id); }
    public List<Vehicle> findAvailable(String type) {
        return store.values().stream()
            .filter(Vehicle::getAvailability)
            .filter(v -> type==null||type.isEmpty()||v.getType().equalsIgnoreCase(type))
            .collect(Collectors.toList());
    }
    public List<Vehicle> findAll()      { return new ArrayList<>(store.values()); }
}
