package domain;

public abstract class Vehicle {
    
    private String licensePlate;
    private String brand;
    private String Driver_Name;

    public Vehicle(String licensePlate, String brand, String Driver_Name) {
        this.licensePlate = licensePlate;
        this.brand = brand;
        this.Driver_Name = Driver_Name;
    }

    public String getDriver_Name(){
        return Driver_Name;
    }

    public void setDriver_Name(String Driver_Name){
        this.Driver_Name = Driver_Name;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public String getBrand() {
        return brand;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public abstract double calculateParkingRate(int hours);

}
    

