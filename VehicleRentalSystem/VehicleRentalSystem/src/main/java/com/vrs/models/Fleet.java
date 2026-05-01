package com.vrs.models;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * FLEET - Aggregate container for all vehicles
 * OOP: Aggregation (vehicles exist independently of fleet)
 * Pattern: Repository-like vehicle management
 */
public class Fleet {
    private String        fleetId;
    private int           totalVehicles;
    private List<Vehicle> vehicles;

    public Fleet(String fleetId) {
        this.fleetId       = fleetId;
        this.vehicles      = new ArrayList<>();
        this.totalVehicles = 0;
    }

    public void addVehicle(Vehicle vehicle) {
        vehicles.add(vehicle);
        totalVehicles++;
        System.out.println("[Fleet] Added: " + vehicle.getVehicleId() + " | Total: " + totalVehicles);
    }

    public void removeVehicle(Vehicle vehicle) {
        vehicles.remove(vehicle);
        totalVehicles--;
        System.out.println("[Fleet] Removed: " + vehicle.getVehicleId() + " | Total: " + totalVehicles);
    }

    /** Return only AVAILABLE vehicles, optionally filtered by type */
    public List<Vehicle> listAvailable(String type) {
        return vehicles.stream()
            .filter(v -> v.getAvailability())
            .filter(v -> type == null || type.isEmpty() || v.getType().equalsIgnoreCase(type))
            .collect(Collectors.toList());
    }

    public List<Vehicle> getAllVehicles() { return vehicles; }
    public String  getFleetId()          { return fleetId; }
    public int     getTotalVehicles()    { return totalVehicles; }

    @Override
    public String toString() {
        return "Fleet{id='" + fleetId + "', total=" + totalVehicles + "}";
    }
}
