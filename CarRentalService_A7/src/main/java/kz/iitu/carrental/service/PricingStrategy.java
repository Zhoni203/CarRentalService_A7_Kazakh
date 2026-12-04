
package kz.iitu.carrental.service;

import kz.iitu.carrental.model.Vehicle;

public interface PricingStrategy {
    double calculatePrice(Vehicle vehicle, int days);
}
