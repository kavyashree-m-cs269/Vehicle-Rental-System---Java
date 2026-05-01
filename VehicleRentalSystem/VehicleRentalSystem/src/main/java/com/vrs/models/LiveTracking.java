package com.vrs.models;

/**
 * LIVE TRACKING - Real-time GPS of a vehicle during active booking
 * OOP: Encapsulation
 */
public class LiveTracking {
    private String  trackingId;
    private String  vehicleId;
    private String  bookingId;
    private double  latitude;
    private double  longitude;
    private boolean active;

    // Inner class for GeoPoint
    public static class GeoPoint {
        public double lat, lng;
        public GeoPoint(double lat, double lng) { this.lat = lat; this.lng = lng; }
        @Override public String toString() { return "(" + lat + ", " + lng + ")"; }
    }

    public LiveTracking(String trackingId, String vehicleId, String bookingId) {
        this.trackingId = trackingId;
        this.vehicleId  = vehicleId;
        this.bookingId  = bookingId;
        this.active     = false;
    }

    public void startTracking() {
        this.active = true;
        System.out.println("[LiveTracking] Started for vehicle: " + vehicleId);
    }

    public void updateLocation(double lat, double lng) {
        if (!active) { System.out.println("[LiveTracking] Not active!"); return; }
        this.latitude  = lat;
        this.longitude = lng;
        System.out.println("[LiveTracking] Vehicle " + vehicleId + " at (" + lat + ", " + lng + ")");
    }

    public GeoPoint getLastKnown() {
        return new GeoPoint(latitude, longitude);
    }

    public void stopTracking() {
        this.active = false;
        System.out.println("[LiveTracking] Stopped for vehicle: " + vehicleId);
    }

    public String  getTrackingId() { return trackingId; }
    public String  getVehicleId()  { return vehicleId; }
    public String  getBookingId()  { return bookingId; }
    public boolean isActive()      { return active; }
    public double  getLatitude()   { return latitude; }
    public double  getLongitude()  { return longitude; }
}
