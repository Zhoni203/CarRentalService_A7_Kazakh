
package kz.iitu.carrental.model;

import java.util.Objects;

public abstract class Vehicle implements Identifiable, Rentable, Comparable<Vehicle> {
    private final String id;
    private final String brand;
    private final String model;
    private final int year;
    private final double dailyRate;
    private boolean available = true;

    protected Vehicle(String id, String brand, String model, int year, double dailyRate) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Көлік ID нөмірін енгізу қажет.");
        if (brand == null || brand.isBlank()) throw new IllegalArgumentException("Көлік маркасын енгізу қажет.");
        if (model == null || model.isBlank()) throw new IllegalArgumentException("Көлік моделін көрсету қажет.");
        if (year < 1950 || year > 2100) throw new IllegalArgumentException("Көліктің шығарылған жылы қате.");
        if (dailyRate <= 0) throw new IllegalArgumentException("Күндік жалдау бағасы нөлден үлкен болуы керек.");
        this.id = id.trim();
        this.brand = brand.trim();
        this.model = model.trim();
        this.year = year;
        this.dailyRate = dailyRate;
    }

    @Override public String getId() { return id; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public int getYear() { return year; }
    public double getDailyRate() { return dailyRate; }
    @Override public void rent(java.time.LocalDate startDate, java.time.LocalDate dueDate)
            throws kz.iitu.carrental.exception.RentalException {
        if (!available) throw new kz.iitu.carrental.exception.VehicleNotAvailableException(
                "Көлік " + id + " қазірдің өзінде жалға берілген.");
        if (startDate == null || dueDate == null || !dueDate.isAfter(startDate))
            throw new kz.iitu.carrental.exception.RentalException("Жалға алу күндері қате.");
        available = false;
    }
    @Override public void returnVehicle() { available = true; }
    @Override public boolean isAvailable() { return available; }

    public abstract String getType();
    public abstract double getTypeMultiplier();

    public double calculateBasePrice(int days) {
        if (days <= 0) throw new IllegalArgumentException("Жалға алу күндерінің саны нөлден үлкен болуы керек.");
        return dailyRate * days * getTypeMultiplier();
    }

    @Override public int compareTo(Vehicle other) {
        return Double.compare(this.dailyRate, other.dailyRate);
    }

    @Override public String toString() {
        return String.format("%s | %s %s (%d) | %.2f KZT/day | %s",
                id, brand, model, year, dailyRate, getType());
    }

    @Override public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Vehicle other)) return false;
        return Objects.equals(id, other.id);
    }
    @Override public int hashCode() { return Objects.hash(id); }
}
