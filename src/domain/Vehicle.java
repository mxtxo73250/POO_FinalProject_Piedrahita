package domain;

import java.io.Serializable;

/**
 * Abstract base class that represents a vehicle in the parking lot.
 */
public abstract class Vehicle implements Serializable {

    private String licensePlate;
    private String brand;
    private String driverName;
    private boolean active = true; // false = desactivado (tiene historial pero ya no se usa)

    /**
     * Creates a new vehicle with its plate, brand, and driver name.
     */
    public Vehicle(String licensePlate, String brand, String driverName) {
        this.licensePlate = licensePlate;
        this.brand = brand;
        this.driverName = driverName;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        if (licensePlate != null && !licensePlate.trim().isEmpty()) {
            this.licensePlate = licensePlate.trim();
        }
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        if (brand != null && !brand.trim().isEmpty()) {
            this.brand = brand.trim();
        }
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        if (driverName != null && !driverName.trim().isEmpty()) {
            this.driverName = driverName.trim();
        }
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Calculates the parking fee: hours (minimum 1) times the rate per hour.
     */
    public double calculateParkingRate(int hours, double ratePerHour) {
        if (hours <= 0) {
            hours = 1; // mínimo 1 hora
        }
        return hours * ratePerHour;
    }

    /**
     * Returns the type name of the vehicle.
     */
    public abstract String getVehicleType();
}
