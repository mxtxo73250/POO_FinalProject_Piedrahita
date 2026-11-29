package domain;

public class Ticket {
    private static int CounterId = 1; // Static counter to generate unique ticket IDs
    private String ticketId;
    private Vehicle vehicle;
    private int checkInTime;
    private int checkOutTime;


public Ticket(String ticketId, Vehicle vehicle, int checkInTime) {
    this.ticketId = "T-" + CounterId++; // Generate unique ticket ID
    this.vehicle = vehicle;
    this.checkInTime = checkInTime;
    this.checkOutTime = -1; // Initialize checkOutTime to -1 
}

public String getTicketId() {
    return ticketId;
}

public Vehicle getVehicle() {
    return vehicle;
}

public int getCheckInTime() {
    return checkInTime;
}

public int getCheckOutTime() {
    return checkOutTime;
}

public void setCheckOutTime(int checkOutTime) {
    this.checkOutTime = checkOutTime;
}

public int CalculateDuration(){
    return checkOutTime - checkInTime;
}


}