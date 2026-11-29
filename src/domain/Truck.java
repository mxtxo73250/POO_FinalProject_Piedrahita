package domain;

public class Truck extends Vehicle {

    
    public Truck(String licensePlate, String brand, String Driver_Name) {
        super(licensePlate, brand, Driver_Name);
    }

    @Override
    public final double calculateParkingRate(int hours) {
        return hours * 3.5; // Example rate calculation for a truck
    }
    
}
