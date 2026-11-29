package domain;
public class Scooter extends Vehicle {

    public Scooter(String licensePlate, String brand, String Driver_Name) {
        super(licensePlate, brand, Driver_Name);
    }

    @Override
    public final double calculateParkingRate(int hours) {
        return hours * 1.0; // Example rate calculation for a scooter
    }
    
}
