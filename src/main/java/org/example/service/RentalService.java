package org.example.service;

import org.example.model.Booking;
import org.example.model.Category;
import org.example.model.Customer;
import org.example.model.Vehicle;
import org.example.persistence.FileDataStore;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The single place where all business rules live. Presenters call this service;
 * they never touch the {@link FileDataStore} directly. Keeping validation here
 * (rather than in the UI) means the rules hold no matter which view triggers a
 * change, and the views stay thin.
 */
@Service
public class RentalService {

    /** Minimum legal driving age — used to sanity-check declared experience. */
    private static final int MIN_DRIVING_AGE = 16;
    private static final int MAX_RENT_DAYS = 60;
    /** Rentals of a week or more get a loyalty discount. */
    private static final int DISCOUNT_FROM_DAYS = 7;
    private static final double LONG_RENTAL_DISCOUNT = 0.10;

    private final FileDataStore store;

    public RentalService(FileDataStore store) {
        this.store = store;
    }

    // =====================================================================
    //  Customers
    // =====================================================================

    public List<Customer> findCustomers() {
        return store.findCustomers();
    }

    public void saveCustomer(Customer c) {
        if (c.getFullName() == null || c.getFullName().trim().length() < 2) {
            throw new ValidationException("Full name must be at least 2 characters.");
        }
        if (c.getAge() < 18 || c.getAge() > 100) {
            throw new ValidationException("Customer age must be between 18 and 100.");
        }
        if (c.getDrivingExperienceYears() < 0) {
            throw new ValidationException("Driving experience cannot be negative.");
        }
        if (c.getDrivingExperienceYears() > c.getAge() - MIN_DRIVING_AGE) {
            throw new ValidationException(
                    "Driving experience is impossible for this age (max "
                            + (c.getAge() - MIN_DRIVING_AGE) + " years).");
        }
        if (c.getId() == null) {
            c.setId(nextCustomerId());
        }
        c.setFullName(c.getFullName().trim());
        store.saveCustomer(c);
    }

    public void deleteCustomer(Integer id) {
        boolean hasBookings = store.findBookings().stream()
                .anyMatch(b -> b.getCustomerId().equals(id));
        if (hasBookings) {
            throw new ValidationException("Cannot delete a customer who still has bookings.");
        }
        store.deleteCustomer(id);
    }

    private int nextCustomerId() {
        return store.findCustomers().stream()
                .mapToInt(Customer::getId).max().orElse(0) + 1;
    }

    // =====================================================================
    //  Vehicles
    // =====================================================================

    public List<Vehicle> findVehicles() {
        return store.findVehicles();
    }

    public void saveVehicle(Vehicle v) {
        if (v.getRegNumber() == null || v.getRegNumber().isBlank()) {
            throw new ValidationException("Registration number is required.");
        }
        v.setRegNumber(v.getRegNumber().trim().toUpperCase());
        if (v.getBrand() == null || v.getBrand().isBlank()) {
            throw new ValidationException("Brand is required.");
        }
        if (v.getModel() == null || v.getModel().isBlank()) {
            throw new ValidationException("Model is required.");
        }
        if (v.getCategory() == null) {
            throw new ValidationException("Category is required.");
        }
        if (v.getBaseDailyRate() <= 0) {
            throw new ValidationException("Daily rate must be positive.");
        }
        if (v.getMileageSinceLastService() < 0) {
            throw new ValidationException("Mileage cannot be negative.");
        }
        // The registration number is the vehicle's identity, and the store
        // upserts by reg number, so re-saving the same reg number updates the
        // existing row rather than creating a duplicate.
        store.saveVehicle(v);
    }

    public void deleteVehicle(String regNumber) {
        boolean hasBookings = store.findBookings().stream()
                .anyMatch(b -> b.getVehicleRegNumber().equalsIgnoreCase(regNumber));
        if (hasBookings) {
            throw new ValidationException("Cannot delete a vehicle that is part of a booking.");
        }
        store.deleteVehicle(regNumber);
    }

    // =====================================================================
    //  Bookings
    // =====================================================================

    public List<Booking> findBookings() {
        return store.findBookings();
    }

    public void saveBooking(Booking b) {
        Customer customer = findCustomer(b.getCustomerId())
                .orElseThrow(() -> new ValidationException("Select a valid customer."));
        Vehicle vehicle = findVehicle(b.getVehicleRegNumber())
                .orElseThrow(() -> new ValidationException("Select a valid vehicle."));

        if (b.getRentDays() < 1 || b.getRentDays() > MAX_RENT_DAYS) {
            throw new ValidationException("Rent days must be between 1 and " + MAX_RENT_DAYS + ".");
        }
        if (vehicle.isServiceDue()) {
            throw new ValidationException(
                    "Vehicle " + vehicle.getRegNumber() + " is due for service and cannot be rented.");
        }
        if (customer.getAge() < vehicle.getCategory().getMinAge()) {
            throw new ValidationException("Customer must be at least "
                    + vehicle.getCategory().getMinAge() + " to rent a "
                    + vehicle.getCategory().getLabel() + " vehicle.");
        }
        if (customer.getDrivingExperienceYears() < vehicle.getCategory().getMinExperienceYears()) {
            throw new ValidationException("Customer needs at least "
                    + vehicle.getCategory().getMinExperienceYears()
                    + " years of experience for a " + vehicle.getCategory().getLabel() + " vehicle.");
        }
        // A vehicle can only be in one booking at a time (no overlapping dates in this model).
        boolean alreadyBooked = store.findBookings().stream()
                .anyMatch(other -> other.getVehicleRegNumber().equalsIgnoreCase(b.getVehicleRegNumber())
                        && !other.getBookingId().equals(b.getBookingId()));
        if (alreadyBooked) {
            throw new ValidationException("Vehicle " + vehicle.getRegNumber() + " is already booked.");
        }

        if (b.getBookingId() == null) {
            b.setBookingId(nextBookingId());
        }
        store.saveBooking(b);
    }

    public void deleteBooking(Integer bookingId) {
        store.deleteBooking(bookingId);
    }

    private int nextBookingId() {
        return store.findBookings().stream()
                .mapToInt(Booking::getBookingId).max().orElse(0) + 1;
    }

    // =====================================================================
    //  Lookups & pricing
    // =====================================================================

    public Optional<Customer> findCustomer(Integer id) {
        return store.findCustomers().stream().filter(c -> c.getId().equals(id)).findFirst();
    }

    public Optional<Vehicle> findVehicle(String regNumber) {
        if (regNumber == null) {
            return Optional.empty();
        }
        return store.findVehicles().stream()
                .filter(v -> v.getRegNumber().equalsIgnoreCase(regNumber)).findFirst();
    }

    /** Total price for a booking, including the long-rental discount. */
    public double totalPrice(Booking b) {
        Vehicle v = findVehicle(b.getVehicleRegNumber()).orElse(null);
        if (v == null) {
            return 0;
        }
        double gross = v.getBaseDailyRate() * b.getRentDays();
        if (b.getRentDays() >= DISCOUNT_FROM_DAYS) {
            gross *= (1 - LONG_RENTAL_DISCOUNT);
        }
        return gross;
    }

    // =====================================================================
    //  Dashboard aggregates
    // =====================================================================

    /** Revenue grouped by vehicle category (only categories with revenue are returned). */
    public Map<String, Double> revenuePerCategory() {
        Map<String, Double> result = new LinkedHashMap<>();
        for (Category cat : Category.values()) {
            double sum = store.findBookings().stream()
                    .filter(b -> findVehicle(b.getVehicleRegNumber())
                            .map(v -> v.getCategory() == cat).orElse(false))
                    .mapToDouble(this::totalPrice)
                    .sum();
            if (sum > 0) {
                result.put(cat.getLabel(), Math.round(sum * 100.0) / 100.0);
            }
        }
        return result;
    }

    /** Number of bookings per category. */
    public Map<String, Double> bookingsPerCategory() {
        Map<String, Double> result = new LinkedHashMap<>();
        for (Category cat : Category.values()) {
            long count = store.findBookings().stream()
                    .filter(b -> findVehicle(b.getVehicleRegNumber())
                            .map(v -> v.getCategory() == cat).orElse(false))
                    .count();
            if (count > 0) {
                result.put(cat.getLabel(), (double) count);
            }
        }
        return result;
    }

    /** Fleet split: how many cars are available to rent vs. due for service. */
    public Map<String, Double> fleetStatus() {
        long serviceDue = store.findVehicles().stream().filter(Vehicle::isServiceDue).count();
        long available = store.findVehicles().size() - serviceDue;
        Map<String, Double> result = new LinkedHashMap<>();
        result.put("Available", (double) available);
        result.put("Service due", (double) serviceDue);
        return result;
    }

    public double totalRevenue() {
        return Math.round(store.findBookings().stream().mapToDouble(this::totalPrice).sum() * 100.0) / 100.0;
    }

    public Optional<Vehicle> topEarningVehicle() {
        return store.findVehicles().stream()
                .max(Comparator.comparingDouble(v -> store.findBookings().stream()
                        .filter(b -> b.getVehicleRegNumber().equalsIgnoreCase(v.getRegNumber()))
                        .mapToDouble(this::totalPrice).sum()));
    }
}
