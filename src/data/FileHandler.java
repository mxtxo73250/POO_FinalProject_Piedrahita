package data;

import domain.ParkingLot;
import domain.Ticket;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

/**
 * Guarda y carga los datos del parqueadero (serialización) y exporta tickets a CSV.
 */
public class FileHandler {

    // Guarda todo el parqueadero en un archivo. Devuelve true si salió bien.
    public static boolean saveState(ParkingLot lot, String filePath) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath))) {
            out.writeObject(lot);
            return true;
        } catch (IOException e) {
            System.out.println("Error al guardar los datos: " + e.getMessage());
            return false;
        }
    }

    // Carga el parqueadero desde el archivo. Devuelve null si no hay datos guardados o hay un error.
    public static ParkingLot loadState(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            return null; // primera vez que se ejecuta el programa
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            ParkingLot lot = (ParkingLot) in.readObject();
            updateTicketCounter(lot);
            return lot;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error al cargar los datos: " + e.getMessage());
            return null;
        }
    }

    // Para que los tickets nuevos no repitan IDs ya usados (T-1, T-2, ...)
    private static void updateTicketCounter(ParkingLot lot) {
        int maxId = 0;
        for (Ticket ticket : lot.getTicketHistory()) {
            int number = Integer.parseInt(ticket.getTicketId().substring(2)); // quita "T-"
            if (number > maxId) {
                maxId = number;
            }
        }
        Ticket.updateCounter(maxId + 1);
    }

    // Exporta una lista de tickets a un archivo CSV. Devuelve true si salió bien.
    public static boolean exportTicketsToCSV(ArrayList<Ticket> tickets, String csvPath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(csvPath, StandardCharsets.UTF_8))) {
            writer.println("ticketId,plate,type,brand,driver,checkIn,checkOut,ratePerHour,totalFee,status");
            for (Ticket t : tickets) {
                String checkOut = "";
                if (t.getCheckOutTime() != null) {
                    checkOut = t.getCheckOutTime().toString();
                }
                writer.println(t.getTicketId() + ","
                        + clean(t.getVehicle().getLicensePlate()) + ","
                        + t.getVehicle().getVehicleType() + ","
                        + clean(t.getVehicle().getBrand()) + ","
                        + clean(t.getVehicle().getDriverName()) + ","
                        + t.getCheckInTime() + ","
                        + checkOut + ","
                        + t.getRatePerHour() + ","
                        + t.getTotalFee() + ","
                        + t.getStatus());
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error al exportar el CSV: " + e.getMessage());
            return false;
        }
    }

    // Quita las comas de un texto para que no rompan las columnas del CSV
    private static String clean(String text) {
        return text.replace(",", " ");
    }
}
