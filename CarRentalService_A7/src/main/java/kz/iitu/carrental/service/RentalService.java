
package kz.iitu.carrental.service;

import kz.iitu.carrental.exception.*;
import kz.iitu.carrental.model.*;
import kz.iitu.carrental.repository.Repository;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class RentalService {
    private static final double LATE_PENALTY_PER_DAY = 5000.0;
    private final Repository<Vehicle> vehicles;
    private final Repository<Customer> customers;
    private final Repository<Rental> rentals;
    private final PricingStrategy pricingStrategy;

    public RentalService(Repository<Vehicle> vehicles, Repository<Customer> customers,
                         Repository<Rental> rentals, PricingStrategy pricingStrategy) {
        this.vehicles = vehicles;
        this.customers = customers;
        this.rentals = rentals;
        this.pricingStrategy = pricingStrategy;
    }

    public List<Vehicle> availableVehicles() {
        return vehicles.findAll().stream().filter(Vehicle::isAvailable)
                .sorted(Comparator.comparing(Vehicle::getDailyRate)).toList();
    }

    public List<Vehicle> searchByType(String type) {
        return availableVehicles().stream()
                .filter(v -> v.getType().equalsIgnoreCase(type)).toList();
    }

    public Rental rent(String vehicleId, String customerId, LocalDate start, int days)
            throws RentalException {
        Vehicle vehicle = vehicles.findById(vehicleId)
                .orElseThrow(() -> new RentalException("Көлік табылмады."));
        customers.findById(customerId)
                .orElseThrow(() -> new RentalException("Клиент табылмады."));
        if (days <= 0 || days > 365) throw new RentalException("Жалға алу мерзімі 1 мен 365 күн аралығында болуы керек.");
        if (availableVehicles().stream().noneMatch(v -> v.getId().equals(vehicleId))) {
            throw new VehicleNotAvailableException("Бұл көлік қазір жалға берілген.");
        }
        LocalDate due = start.plusDays(days);
        double price = pricingStrategy.calculatePrice(vehicle, days);
        vehicle.rent(start, due);
        Rental rental = new Rental("R" + (rentals.size() + 1), vehicleId, customerId, start, due, price);
        rentals.add(rental);
        return rental;
    }

    public double returnVehicle(String rentalId, LocalDate returnDate) throws RentalException {
        Rental rental = rentals.findById(rentalId)
                .orElseThrow(() -> new RentalException("Жалға алу жазбасы табылмады."));
        if (!rental.isActive()) throw new RentalException("Бұл жалға алу бұрын аяқталған.");
        if (returnDate.isBefore(rental.getStartDate())) throw new RentalException("Қайтару күні қате.");
        rental.close(returnDate);
        vehicles.findById(rental.getVehicleId()).ifPresent(Vehicle::returnVehicle);
        long lateDays = Math.max(0, ChronoUnit.DAYS.between(rental.getDueDate(), returnDate));
        return lateDays * LATE_PENALTY_PER_DAY;
    }

    public Map<String, Long> countVehiclesByType() {
        return vehicles.findAll().stream().collect(Collectors.groupingBy(
                Vehicle::getType, Collectors.counting()));
    }

    public List<Rental> activeRentals() {
        return rentals.findAll().stream().filter(Rental::isActive).toList();
    }

    public double totalRentalRevenue() {
        return rentals.findAll().stream().mapToDouble(Rental::getTotalPrice).sum();
    }

    public List<Vehicle> sortByPriceDescending() {
        return vehicles.findAll().stream()
                .sorted(Comparator.comparing(Vehicle::getDailyRate).reversed()).toList();
    }

    public List<Vehicle> getVehicles() { return vehicles.findAll(); }
    public List<Customer> getCustomers() { return customers.findAll(); }
    public List<Rental> getRentals() { return rentals.findAll(); }
}
