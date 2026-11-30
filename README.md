# Smart Parking System

Proyecto final de Programación Orientada a Objetos (Java).

**Integrantes:**
- Sergio
- _[Nombre del compañero]_

## Descripción

Aplicación de consola para el personal de un parqueadero. Permite registrar el ingreso y la salida de vehículos, calcular el valor a pagar según el tiempo de permanencia, consultar los cupos disponibles y revisar la actividad del parqueadero (historial, filtros y reportes). Los datos se guardan entre ejecuciones y se pueden exportar a CSV.

## Funcionalidades

- **Ingreso:** verifica que haya cupos y que el vehículo no tenga otro ingreso activo. Un vehículo desactivado no puede ingresar hasta que se reactive.
- **Salida:** calcula el valor a pagar y libera el cupo.
- **Consultas:** vehículos dentro del parqueadero, cupos libres y ocupados.
- **Búsquedas y filtros:**
  - Búsqueda por placa exacta, indicando si el vehículo tiene un ingreso activo.
  - Búsqueda por placa parcial (lista todas las coincidencias).
  - Filtro de movimientos por intervalo de fechas y por estado (activo o cerrado).
  - Si no hay resultados, el sistema lo indica.
- **Reportes:** entradas, salidas, ingresos y ocupación por período.
- **CRUD de vehículos:** registrar, consultar, listar, modificar y eliminar. Si el vehículo no tiene movimientos se elimina; si tiene historial, solo se desactiva.
- **Tarifas por tipo de vehículo:** ver y modificar.
- **Persistencia:** los datos se guardan automáticamente en `parking_data.dat` y se recuperan al abrir el programa.
- **Exportar a CSV:** historial completo o movimientos filtrados.
- **Apoyo a decisiones:** el sistema muestra una alerta cuando la ocupación llega al 90% o más de la capacidad.

## Reglas de negocio (decisiones del equipo)

- **Cobro por hora iniciada:** 2 horas y 30 minutos se cobran como 3 horas. El mínimo es 1 hora.
- **Tarifa por tipo de vehículo** (valor por hora inicial): Car 2.0, ElectricCar 3.0, Motorcycle 1.5, Scooter 1.0, Truck 3.5.
- **Cambio de tarifa:** cada ticket guarda la tarifa vigente al momento del ingreso. Si la tarifa cambia mientras el vehículo está dentro, paga la tarifa con la que entró.
- **Placas:** se guardan en mayúsculas y no se distingue entre mayúsculas y minúsculas al buscar. La placa no se puede modificar porque identifica al vehículo.
- **Filtro por fechas:** usa la fecha de entrada del vehículo. En los reportes, los ingresos se cuentan según la fecha de salida (cuando se cobra).
- **Alerta de ocupación:** se activa con el 90% de la capacidad o más.

## Requisitos

- JDK 17 o superior (probado con Java 25).
- Visual Studio Code con el _Extension Pack for Java_ (opcional, también se puede usar la terminal).

## Compilación y ejecución

Desde la carpeta raíz del proyecto (la que contiene `src`):

**Windows (PowerShell):**

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Path src -Recurse -Filter *.java).FullName
java -cp out ui.MainMenu
```

**Linux, macOS o Git Bash:**

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out ui.MainMenu
```

**Desde VS Code:** abrir `src/ui/MainMenu.java` y presionar **Run** sobre el método `main`.

La primera vez que se ejecuta, el programa pide la capacidad del parqueadero. Después recuerda los datos guardados.

## Ejemplo de uso

Con un parqueadero de 2 cupos:

```
Capacidad del parqueadero (número de cupos): 2
...
Elige una opción: 1
Placa: AAA111
Vehículo nuevo, vamos a registrarlo.
Marca: Mazda
Nombre del conductor: Ana
Tipo de vehículo:
  1) Car
  2) ElectricCar
  3) Motorcycle
  4) Scooter
  5) Truck
Elige el tipo: 1
Hora de entrada (ejemplo 2026-11-29 08:30, o Enter para ahora): 2026-11-29 08:00
Ingreso registrado. Ticket: T-1 | Tarifa por hora: 2.0
Cupos totales: 2 | Ocupados: 1 | Libres: 1 (50% ocupado)
```

Cuando el último cupo está ocupado, un nuevo ingreso se rechaza:

```
Elige una opción: 1
Placa: CCC333
Ingreso rechazado: el parqueadero está lleno.
```

Al registrar una salida válida, el cupo se libera y se muestra el cobro:

```
Elige una opción: 2
Placa: AAA111
Hora de salida (ejemplo 2026-11-29 08:30, o Enter para ahora): 2026-11-29 10:30
Salida registrada. Horas cobradas: 3 | Tarifa por hora: 2.0
TOTAL A PAGAR: 6.0
Cupo liberado.
```

## Estructura del proyecto

```
src/
├── data/
│   └── FileHandler.java     (guardar/cargar datos y exportar CSV)
├── domain/
│   ├── Vehicle.java         (clase abstracta)
│   ├── Car.java
│   ├── ElectricCar.java
│   ├── Motorcycle.java
│   ├── Scooter.java
│   ├── Truck.java
│   ├── Tariff.java          (tarifa por hora de cada tipo)
│   ├── Ticket.java          (ingreso y salida de un vehículo)
│   └── ParkingLot.java      (cupos, vehículos, historial, búsquedas y reportes)
└── ui/
    └── MainMenu.java        (menú de consola)
```

## Diagrama de clases

```mermaid
classDiagram
    class Vehicle {
        <<abstract>>
        -String licensePlate
        -String brand
        -String driverName
        -boolean active
        +getVehicleType() String
        +calculateParkingRate(hours, ratePerHour) double
    }
    class Car
    class ElectricCar
    class Motorcycle
    class Scooter
    class Truck

    Vehicle <|-- Car
    Vehicle <|-- ElectricCar
    Vehicle <|-- Motorcycle
    Vehicle <|-- Scooter
    Vehicle <|-- Truck

    class Ticket {
        -String ticketId
        -LocalDateTime checkInTime
        -LocalDateTime checkOutTime
        -double ratePerHour
        -double totalFee
        -String status
        +calculateDuration() int
    }

    class Tariff {
        -HashMap~String, Double~ rates
        +getRate(vehicleType) double
        +setRate(vehicleType, newRate) boolean
    }

    class ParkingLot {
        -int capacity
        -ArrayList~Vehicle~ vehicles
        -ArrayList~Ticket~ activeTickets
        -ArrayList~Ticket~ ticketHistory
        +registerEntry(ticket) boolean
        +processExit(licensePlate, checkOutTime) double
        +filterTickets(from, to, status) ArrayList
        +generateReport(from, to) String
        +isNearCapacity() boolean
    }

    class FileHandler {
        +saveState(lot, filePath) boolean
        +loadState(filePath) ParkingLot
        +exportTicketsToCSV(tickets, csvPath) boolean
    }

    class MainMenu {
        +main(args)
    }

    Ticket --> Vehicle : vehicle
    ParkingLot "1" o-- "*" Vehicle : registra
    ParkingLot "1" o-- "*" Ticket : activos e historial
    ParkingLot "1" *-- "1" Tariff : tarifas
    FileHandler ..> ParkingLot
    MainMenu ..> ParkingLot
    MainMenu ..> FileHandler
```

## Archivos que genera el programa

| Archivo | Contenido |
|---|---|
| `parking_data.dat` | Datos guardados del parqueadero (vehículos, tarifas, historial) |
| `historial.csv` | Historial completo exportado desde el menú |
| `movimientos_filtrados.csv` | Movimientos filtrados exportados desde el menú |
