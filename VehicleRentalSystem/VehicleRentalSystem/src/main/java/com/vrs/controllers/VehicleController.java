package com.vrs.controllers;

import com.vrs.models.*;
import com.vrs.dao.VehicleDAO;
import com.vrs.views.ConsoleView;
import java.util.List;

/**
 * VEHICLE CONTROLLER - MVC Controller layer
 * Handles: Search Vehicle, View Vehicle Details, Check Availability
 * From Use Case: Customer Actions → Search Vehicle / View Vehicle Details
 * From Activity Diagram: Search Vehicle → Check Availability
 */
public class VehicleController {

    private final VehicleDAO vehicleDAO;
    private final ConsoleView view;

    public VehicleController() {
        this.vehicleDAO = new VehicleDAO();
        this.view       = new ConsoleView();
    }

    /**
     * USE CASE: Search Vehicle
     * ACTIVITY: Customer searches → System checks availability
     */
    public List<Vehicle> searchVehicles(String type) {
        view.showMessage("\n[VehicleController] Searching vehicles — Type: "
                         + (type == null || type.isEmpty() ? "ALL" : type));
        List<Vehicle> results = vehicleDAO.findAvailable(type);
        if (results.isEmpty()) {
            view.showError("No available vehicles found.");
        } else {
            view.showMessage("Found " + results.size() + " vehicle(s):");
            results.forEach(v -> view.showMessage("  " + v));
        }
        return results;
    }

    /**
     * USE CASE: View Vehicle Details
     */
    public Vehicle getVehicleDetails(String vehicleId) {
        view.showMessage("[VehicleController] Fetching details for: " + vehicleId);
        Vehicle v = vehicleDAO.findById(vehicleId);
        if (v == null) {
            view.showError("Vehicle not found: " + vehicleId);
            return null;
        }
        view.showMessage("Details: " + v.getDetails());
        return v;
    }

    /**
     * ADMIN: Add vehicle to fleet
     */
    public Vehicle addVehicle(String vehicleId, String type, String make, String model,
                               int year, String plate, double pricePerDay, String fleetId) {
        view.showMessage("[VehicleController] Adding vehicle: " + vehicleId);
        Vehicle v = new Vehicle(vehicleId, type, make, model, year, plate, pricePerDay, fleetId);
        vehicleDAO.save(v);
        AuditLog.record("ADMIN", "VEHICLE_ADDED", vehicleId);
        view.showSuccess("Vehicle added: " + v);
        return v;
    }

    /**
     * ADMIN: Update vehicle status (STATE pattern)
     */
    public void updateVehicleStatus(String vehicleId, Vehicle.VehicleStatus newStatus) {
        Vehicle v = vehicleDAO.findById(vehicleId);
        if (v == null) { view.showError("Vehicle not found."); return; }
        v.updateStatus(newStatus);
        vehicleDAO.save(v);
        AuditLog.record("ADMIN", "VEHICLE_STATUS_UPDATED", vehicleId);
    }

    public List<Vehicle> getAllVehicles() {
        return vehicleDAO.findAll();
    }
}
