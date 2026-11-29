package domain;

public class ParkingService {
    private String ticketId;
    private int stars; // Ej: de 1 a 5 estrellas
    private String comment;

    public ParkingService(String ticketId, int stars, String comment) {
        this.ticketId = ticketId;
        this.stars = stars;
        this.comment = comment;
    }

    public void showEvaluationDetails() {
        System.out.println("Calificación: " + stars + " estrellas. Comentario: " + comment);
    }
    
    // Getters y setters...
}
