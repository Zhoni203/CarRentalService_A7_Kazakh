
package kz.iitu.carrental.service;

import kz.iitu.carrental.model.*;
import kz.iitu.carrental.repository.Repository;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class DataStore {
    private final Path dataDir = Paths.get("data");
    private final Path vehiclesFile = dataDir.resolve("vehicles.csv");
    private final Path customersFile = dataDir.resolve("customers.csv");
    private final Path rentalsFile = dataDir.resolve("rentals.csv");

    public void load(Repository<Vehicle> vehicles, Repository<Customer> customers,
                     Repository<Rental> rentals) throws IOException {
        Files.createDirectories(dataDir);
        if (Files.exists(vehiclesFile)) {
            for (String line : Files.readAllLines(vehiclesFile)) {
                try {
                    String[] p = line.split(",", -1);
                    Vehicle v = switch (p[1]) {
                        case "Car" -> new Car(p[0], p[2], p[3], Integer.parseInt(p[4]),
                                Double.parseDouble(p[5]), p[6], Integer.parseInt(p[7]));
                        case "Truck" -> new Truck(p[0], p[2], p[3], Integer.parseInt(p[4]),
                                Double.parseDouble(p[5]), p[6], Double.parseDouble(p[7]));
                        case "Motorcycle" -> new Motorcycle(p[0], p[2], p[3], Integer.parseInt(p[4]),
                                Double.parseDouble(p[5]), p[6], Integer.parseInt(p[7]));
                        default -> null;
                    };
                    if (v != null) vehicles.add(v);
                } catch (RuntimeException ex) { System.err.println("Қате көлік жазбасы өткізіліп кетті: " + line); }
            }
        }
        if (Files.exists(customersFile)) {
            for (String line : Files.readAllLines(customersFile)) {
                try {
                    String[] p = line.split(",", -1);
                    customers.add(new Customer(p[0], p[1], p[2]));
                } catch (RuntimeException ex) { System.err.println("Қате клиент жазбасы өткізіліп кетті: " + line); }
            }
        }
        if (Files.exists(rentalsFile)) {
            for (String line : Files.readAllLines(rentalsFile)) {
                try {
                    String[] p = line.split(",", -1);
                    Rental r = new Rental(p[0], p[1], p[2], LocalDate.parse(p[3]),
                            LocalDate.parse(p[4]), Double.parseDouble(p[5]));
                    if (!p[6].isBlank()) {
                        r.close(LocalDate.parse(p[6]));
                    } else {
                        vehicles.findById(r.getVehicleId()).ifPresent(v -> {
                            try { v.rent(r.getStartDate(), r.getDueDate()); }
                            catch (Exception ignored) { System.err.println("Белсенді жалға алуды қалпына келтіру мүмкін болмады: " + v.getId()); }
                        });
                    }
                    rentals.add(r);
                } catch (RuntimeException ex) { System.err.println("Қате жалға алу жазбасы өткізіліп кетті: " + line); }
            }
        }
    }

    public void save(Repository<Vehicle> vehicles, Repository<Customer> customers,
                     Repository<Rental> rentals) throws IOException {
        Files.createDirectories(dataDir);
        List<String> vehicleLines = new ArrayList<>();
        for (Vehicle v : vehicles.findAll()) {
            String extra = v instanceof Car c ? String.valueOf(c.getSeats())
                    : v instanceof Truck t ? String.valueOf(t.getLoadCapacityTons())
                    : String.valueOf(((Motorcycle) v).getEngineCc());
            vehicleLines.add(String.join(",", v.getId(), v.getType(), v.getBrand(), v.getModel(),
                    String.valueOf(v.getYear()), String.valueOf(v.getDailyRate()),
                    ((MotorVehicle) v).getFuelType(), extra));
        }
        Files.write(vehiclesFile, vehicleLines);
        List<String> customerLines = customers.findAll().stream()
                .map(c -> String.join(",", c.getId(), c.getName(), c.getPhone())).toList();
        Files.write(customersFile, customerLines);
        List<String> rentalLines = rentals.findAll().stream()
                .map(r -> String.join(",", r.getId(), r.getVehicleId(), r.getCustomerId(),
                        r.getStartDate().toString(), r.getDueDate().toString(),
                        String.valueOf(r.getTotalPrice()),
                        r.getReturnDate() == null ? "" : r.getReturnDate().toString())).toList();
        Files.write(rentalsFile, rentalLines);
    }
}
