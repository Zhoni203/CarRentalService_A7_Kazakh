
package kz.iitu.carrental.model;

import kz.iitu.carrental.exception.RentalException;
import java.time.LocalDate;

public interface Rentable {
    void rent(LocalDate startDate, LocalDate dueDate) throws RentalException;
    void returnVehicle();
    boolean isAvailable();
}
