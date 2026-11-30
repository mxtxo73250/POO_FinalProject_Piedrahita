package ui;

import data.FileHandler;
import domain.Car;
import domain.ElectricCar;
import domain.Motorcycle;
import domain.ParkingLot;
import domain.Scooter;
import domain.Ticket;
import domain.Truck;
import domain.Vehicle;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Menú de consola del Smart Parking System.
 */
public class MainMenu {

    private static final String DATA_FILE = "parking_data.dat";
    private static final String[] VEHICLE_TYPES = {"Car", "ElectricCar", "Motorcycle", "Scooter", "Truck"};
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static Scanner scanner = new Scanner(System.in);
    private static ParkingLot lot;

    // ================= PROGRAMA PRINCIPAL =================

    public static void main(String[] args) {
        lot = FileHandler.loadState(DATA_FILE);
        if (lot == null) {
            System.out.println("Bienvenido. No hay datos guardados, vamos a crear el parqueadero.");
            int capacity = 0;
            while (capacity <= 0) {
                capacity = readInt("Capacidad del parqueadero (número de cupos): ");
            }
            lot = new ParkingLot(capacity);
            save();
        } else {
            System.out.println("Datos cargados correctamente.");
        }

        boolean running = true;
        while (running) {
            printMenu();
            int option = readInt("Elige una opción: ");
            System.out.println();
            switch (option) {
                case 1:
                    registerEntry();
                    break;
                case 2:
                    registerExit();
                    break;
                case 3:
                    showVehiclesInside();
                    break;
                case 4:
                    searchExactPlate();
                    break;
                case 5:
                    searchPartialPlate();
                    break;
                case 6:
                    filterMovements();
                    break;
                case 7:
                    showHistory();
                    break;
                case 8:
                    showReport();
                    break;
                case 9:
                    vehiclesMenu();
                    break;
                case 10:
                    tariffsMenu();
                    break;
                case 11:
                    exportMenu();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }

        save();
        System.out.println("Datos guardados. ¡Hasta luego!");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("========== SMART PARKING SYSTEM ==========");
        showStatus();
        System.out.println("------------------------------------------");
        System.out.println(" 1. Registrar ingreso");
        System.out.println(" 2. Registrar salida y cobrar");
        System.out.println(" 3. Ver vehículos dentro y cupos");
        System.out.println(" 4. Buscar vehículo por placa exacta");
        System.out.println(" 5. Buscar vehículos por placa parcial");
        System.out.println(" 6. Filtrar movimientos por fechas y estado");
        System.out.println(" 7. Ver historial completo");
        System.out.println(" 8. Reporte de ocupación e ingresos");
        System.out.println(" 9. Administrar vehículos");
        System.out.println("10. Administrar tarifas");
        System.out.println("11. Exportar a CSV");
        System.out.println(" 0. Guardar y salir");
    }

    // Muestra los cupos y, si el parqueadero casi se llena, una alerta
    private static void showStatus() {
        System.out.println("Cupos totales: " + lot.getCapacity()
                + " | Ocupados: " + lot.getOccupiedSpaces()
                + " | Libres: " + lot.getFreeSpaces()
                + " (" + Math.round(lot.getOccupancyPercentage()) + "% ocupado)");
        if (lot.isNearCapacity()) {
            System.out.println("*** ALERTA: ocupación alta, el parqueadero está al "
                    + Math.round(lot.getOccupancyPercentage()) + "% de su capacidad ***");
        }
    }

    // ================= INGRESO Y SALIDA =================

    private static void registerEntry() {
        String plate = readRequired("Placa: ").toUpperCase();

        if (!lot.hasFreeSpace()) {
            System.out.println("Ingreso rechazado: el parqueadero está lleno.");
            return;
        }
        if (lot.hasActiveEntry(plate)) {
            System.out.println("Ingreso rechazado: ese vehículo ya tiene un ingreso activo.");
            return;
        }

        Vehicle vehicle = lot.findVehicleByPlate(plate);
        if (vehicle == null) {
            System.out.println("Vehículo nuevo, vamos a registrarlo.");
            vehicle = createVehicle(plate);
            if (vehicle == null) {
                return;
            }
        } else if (!vehicle.isActive()) {
            System.out.println("Ingreso rechazado: el vehículo está desactivado (puedes reactivarlo en Administrar vehículos).");
            return;
        }

        LocalDateTime time = readDateTime("Hora de entrada");
        Ticket ticket = new Ticket(vehicle, time);
        if (lot.registerEntry(ticket)) {
            System.out.println("Ingreso registrado. Ticket: " + ticket.getTicketId()
                    + " | Tarifa por hora: " + ticket.getRatePerHour());
            save();
            showStatus();
        } else {
            System.out.println("No se pudo registrar el ingreso.");
        }
    }

    private static void registerExit() {
        String plate = readRequired("Placa: ").toUpperCase();
        Ticket ticket = lot.findTicketByPlate(plate);
        if (ticket == null) {
            System.out.println("Ese vehículo no tiene un ingreso activo.");
            return;
        }

        LocalDateTime time = readDateTime("Hora de salida");
        try {
            double fee = lot.processExit(plate, time);
            System.out.println("Salida registrada. Horas cobradas: " + ticket.calculateDuration()
                    + " | Tarifa por hora: " + ticket.getRatePerHour());
            System.out.println("TOTAL A PAGAR: " + fee);
            System.out.println("Cupo liberado.");
            save();
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= CONSULTAS =================

    private static void showVehiclesInside() {
        ArrayList<Ticket> inside = lot.getActiveTickets();
        if (inside.isEmpty()) {
            System.out.println("No hay vehículos dentro del parqueadero.");
        } else {
            System.out.println("Vehículos dentro del parqueadero:");
            for (Ticket ticket : inside) {
                printTicket(ticket);
            }
        }
        showStatus();
    }

    private static void searchExactPlate() {
        String plate = readRequired("Placa exacta: ").toUpperCase();
        Vehicle vehicle = lot.findVehicleByPlate(plate);
        if (vehicle == null) {
            System.out.println("No se encontró ningún vehículo con esa placa.");
            return;
        }
        printVehicle(vehicle);
        Ticket ticket = lot.findTicketByPlate(plate);
        if (ticket != null) {
            System.out.println("Tiene un ingreso ACTIVO:");
            printTicket(ticket);
        } else {
            System.out.println("No tiene un ingreso activo.");
        }
    }

    private static void searchPartialPlate() {
        String part = readRequired("Parte de la placa: ");
        ArrayList<Vehicle> found = lot.searchVehiclesByPlatePart(part);
        if (found.isEmpty()) {
            System.out.println("No se encontraron resultados.");
            return;
        }
        System.out.println("Coincidencias (" + found.size() + "):");
        for (Vehicle vehicle : found) {
            printVehicle(vehicle);
        }
    }

    // Pide fechas y estado, y devuelve la lista filtrada (null si hubo un error)
    private static ArrayList<Ticket> askFilter() {
        LocalDate from = readDate("Fecha desde");
        LocalDate to = readDate("Fecha hasta");
        if (to.isBefore(from)) {
            System.out.println("La fecha final no puede ser antes de la inicial.");
            return null;
        }
        System.out.println("Estado: 1) Todos  2) Activos  3) Cerrados");
        int option = readInt("Elige: ");
        String status = null;
        if (option == 2) {
            status = "ACTIVE";
        } else if (option == 3) {
            status = "CLOSED";
        }
        return lot.filterTickets(from.atStartOfDay(), to.atTime(23, 59, 59), status);
    }

    private static void filterMovements() {
        System.out.println("(El filtro usa la fecha de entrada del vehículo)");
        ArrayList<Ticket> result = askFilter();
        if (result == null) {
            return;
        }
        if (result.isEmpty()) {
            System.out.println("No se encontraron movimientos con ese filtro.");
            return;
        }
        System.out.println("Movimientos encontrados (" + result.size() + "):");
        for (Ticket ticket : result) {
            printTicket(ticket);
        }
    }

    private static void showHistory() {
        ArrayList<Ticket> history = lot.getTicketHistory();
        if (history.isEmpty()) {
            System.out.println("Todavía no hay movimientos.");
            return;
        }
        System.out.println("Historial de entradas y salidas (" + history.size() + "):");
        for (Ticket ticket : history) {
            printTicket(ticket);
        }
    }

    private static void showReport() {
        LocalDate from = readDate("Fecha desde");
        LocalDate to = readDate("Fecha hasta");
        if (to.isBefore(from)) {
            System.out.println("La fecha final no puede ser antes de la inicial.");
            return;
        }
        System.out.println(lot.generateReport(from.atStartOfDay(), to.atTime(23, 59, 59)));
    }

    // ================= VEHÍCULOS (CRUD) =================

    private static void vehiclesMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Administrar vehículos ---");
            System.out.println("1. Registrar vehículo");
            System.out.println("2. Listar vehículos");
            System.out.println("3. Modificar vehículo");
            System.out.println("4. Eliminar vehículo");
            System.out.println("5. Reactivar vehículo");
            System.out.println("0. Volver");
            int option = readInt("Elige una opción: ");
            switch (option) {
                case 1:
                    registerVehicle();
                    break;
                case 2:
                    listVehicles();
                    break;
                case 3:
                    modifyVehicle();
                    break;
                case 4:
                    deleteVehicle();
                    break;
                case 5:
                    reactivateVehicle();
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
    }

    private static void registerVehicle() {
        String plate = readRequired("Placa: ").toUpperCase();
        if (lot.findVehicleByPlate(plate) != null) {
            System.out.println("Ya existe un vehículo con esa placa.");
            return;
        }
        Vehicle vehicle = createVehicle(plate);
        if (vehicle != null && lot.registerVehicle(vehicle)) {
            System.out.println("Vehículo registrado.");
            save();
        }
    }

    private static void listVehicles() {
        ArrayList<Vehicle> vehicles = lot.getVehicles();
        if (vehicles.isEmpty()) {
            System.out.println("No hay vehículos registrados.");
            return;
        }
        for (Vehicle vehicle : vehicles) {
            printVehicle(vehicle);
        }
    }

    private static void modifyVehicle() {
        String plate = readRequired("Placa del vehículo a modificar: ").toUpperCase();
        if (lot.findVehicleByPlate(plate) == null) {
            System.out.println("No existe un vehículo con esa placa.");
            return;
        }
        String brand = readRequired("Nueva marca: ");
        String driver = readRequired("Nuevo nombre del conductor: ");
        lot.updateVehicle(plate, brand, driver);
        System.out.println("Vehículo actualizado.");
        save();
    }

    private static void deleteVehicle() {
        String plate = readRequired("Placa del vehículo a eliminar: ").toUpperCase();
        System.out.println(lot.removeVehicle(plate));
        save();
    }

    private static void reactivateVehicle() {
        String plate = readRequired("Placa del vehículo a reactivar: ").toUpperCase();
        if (lot.setVehicleActive(plate, true)) {
            System.out.println("Vehículo reactivado.");
            save();
        } else {
            System.out.println("No existe un vehículo con esa placa.");
        }
    }

    // ================= TARIFAS =================

    private static void tariffsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Administrar tarifas ---");
            System.out.println("1. Ver tarifas");
            System.out.println("2. Modificar una tarifa");
            System.out.println("0. Volver");
            int option = readInt("Elige una opción: ");
            switch (option) {
                case 1:
                    listTariffs();
                    break;
                case 2:
                    modifyTariff();
                    break;
                case 0:
                    back = true;
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        }
    }

    private static void listTariffs() {
        System.out.println("Tarifa por hora de cada tipo:");
        for (String type : VEHICLE_TYPES) {
            System.out.println("  " + type + ": " + lot.getTariff().getRate(type));
        }
    }

    private static void modifyTariff() {
        String type = chooseType();
        if (type == null) {
            return;
        }
        double newRate = readDouble("Nueva tarifa por hora para " + type + ": ");
        if (lot.getTariff().setRate(type, newRate)) {
            System.out.println("Tarifa actualizada. Se aplica a los ingresos nuevos;"
                    + " los vehículos que ya están dentro pagan la tarifa con la que entraron.");
            save();
        } else {
            System.out.println("Valor no válido: la tarifa debe ser mayor que 0.");
        }
    }

    // ================= EXPORTAR =================

    private static void exportMenu() {
        System.out.println("Exportar a CSV: 1) Historial completo  2) Movimientos filtrados  0) Volver");
        int option = readInt("Elige: ");
        if (option == 1) {
            if (FileHandler.exportTicketsToCSV(lot.getTicketHistory(), "historial.csv")) {
                System.out.println("Archivo creado: historial.csv (en la carpeta del proyecto)");
            }
        } else if (option == 2) {
            ArrayList<Ticket> result = askFilter();
            if (result == null) {
                return;
            }
            if (result.isEmpty()) {
                System.out.println("No hay movimientos con ese filtro, no se creó el archivo.");
            } else if (FileHandler.exportTicketsToCSV(result, "movimientos_filtrados.csv")) {
                System.out.println("Archivo creado: movimientos_filtrados.csv (en la carpeta del proyecto)");
            }
        }
    }

    // ================= AYUDAS PARA MOSTRAR =================

    private static void printVehicle(Vehicle vehicle) {
        String line = vehicle.getLicensePlate() + " | " + vehicle.getVehicleType()
                + " | " + vehicle.getBrand() + " | " + vehicle.getDriverName();
        if (!vehicle.isActive()) {
            line = line + " | DESACTIVADO";
        }
        System.out.println(line);
    }

    private static void printTicket(Ticket ticket) {
        String out;
        if (ticket.getCheckOutTime() == null) {
            out = "adentro";
        } else {
            out = ticket.getCheckOutTime().format(DATE_TIME_FORMAT);
        }
        System.out.println(ticket.getTicketId()
                + " | " + ticket.getVehicle().getLicensePlate()
                + " | " + ticket.getVehicle().getVehicleType()
                + " | entrada: " + ticket.getCheckInTime().format(DATE_TIME_FORMAT)
                + " | salida: " + out
                + " | total: " + ticket.getTotalFee()
                + " | " + ticket.getStatus());
    }

    // ================= AYUDAS PARA LEER DATOS =================

    private static void save() {
        FileHandler.saveState(lot, DATA_FILE);
    }

    private static String readText(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    // Lee texto y no deja continuar si está vacío
    private static String readRequired(String message) {
        String text = readText(message);
        while (text.isEmpty()) {
            System.out.println("Este dato no puede estar vacío.");
            text = readText(message);
        }
        return text;
    }

    private static int readInt(String message) {
        while (true) {
            String text = readText(message);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Escribe un número válido.");
            }
        }
    }

    private static double readDouble(String message) {
        while (true) {
            String text = readText(message);
            try {
                return Double.parseDouble(text);
            } catch (NumberFormatException e) {
                System.out.println("Escribe un número válido (usa punto para los decimales).");
            }
        }
    }

    // Si el usuario solo presiona Enter, usa la fecha y hora de ahora
    private static LocalDateTime readDateTime(String message) {
        while (true) {
            String text = readText(message + " (ejemplo 2026-11-29 08:30, o Enter para ahora): ");
            if (text.isEmpty()) {
                return LocalDateTime.now().withNano(0);
            }
            try {
                return LocalDateTime.parse(text, DATE_TIME_FORMAT);
            } catch (DateTimeParseException e) {
                System.out.println("Formato no válido. Usa año-mes-día hora:minuto, por ejemplo 2026-11-29 08:30");
            }
        }
    }

    private static LocalDate readDate(String message) {
        while (true) {
            String text = readText(message + " (ejemplo 2026-11-29): ");
            try {
                return LocalDate.parse(text);
            } catch (DateTimeParseException e) {
                System.out.println("Formato no válido. Usa año-mes-día, por ejemplo 2026-11-29");
            }
        }
    }

    // Muestra los tipos de vehículo y devuelve el elegido (null si la opción no es válida)
    private static String chooseType() {
        System.out.println("Tipo de vehículo:");
        for (int i = 0; i < VEHICLE_TYPES.length; i++) {
            System.out.println("  " + (i + 1) + ") " + VEHICLE_TYPES[i]);
        }
        int option = readInt("Elige el tipo: ");
        if (option < 1 || option > VEHICLE_TYPES.length) {
            System.out.println("Tipo no válido.");
            return null;
        }
        return VEHICLE_TYPES[option - 1];
    }

    // Pide los datos del vehículo y crea el objeto del tipo elegido (null si cancela)
    private static Vehicle createVehicle(String plate) {
        String brand = readRequired("Marca: ");
        String driver = readRequired("Nombre del conductor: ");
        String type = chooseType();
        if (type == null) {
            return null;
        }
        switch (type) {
            case "Car":
                return new Car(plate, brand, driver);
            case "ElectricCar":
                return new ElectricCar(plate, brand, driver);
            case "Motorcycle":
                return new Motorcycle(plate, brand, driver);
            case "Scooter":
                return new Scooter(plate, brand, driver);
            default:
                return new Truck(plate, brand, driver);
        }
    }
}
