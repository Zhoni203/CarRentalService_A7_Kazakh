
package kz.iitu.carrental.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Rental implements Identifiable {
    private final String id;
    private final String vehicleId;
    private final String customerId;
    private final LocalDate startDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private final double totalPrice;

    public Rental(String id, String vehicleId, String customerId, LocalDate startDate,
                  LocalDate dueDate, double totalPrice) {
        if (id == null || id.isBlank() || vehicleId == null || customerId == null ||
                startDate == null || dueDate == null || !dueDate.isAfter(startDate) || totalPrice < 0) {
            throw new IllegalArgumentException("Жалға алу туралы ақпарат қате.");
        }
        this.id = id;
        this.vehicleId = vehicleId;
        this.customerId = customerId;
        this.startDate = startDate;
        this.dueDate = dueDate;
        this.totalPrice = totalPrice;
    }
    @Override public String getId() { return id; }
    public String getVehicleId() { return vehicleId; }
    public String getCustomerId() { return customerId; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getTotalPrice() { return totalPrice; }
    public void close(LocalDate date) { this.returnDate = date; }
    public boolean isActive() { return returnDate == null; }
    public long getDays() { return Math.max(1, ChronoUnit.DAYS.between(startDate, dueDate)); }
}
