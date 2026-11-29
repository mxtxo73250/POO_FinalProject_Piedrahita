package domain;
public class ElectricCar extends Vehicle {

    public ElectricCar(String licensePlate, String brand, String Driver_Name) {
        super(licensePlate, brand, Driver_Name);
    }

    @Override
    public final double calculateParkingRate(int hours) {
        return hours * 3.0; // Example rate calculation for an electric car
    }
    
}
