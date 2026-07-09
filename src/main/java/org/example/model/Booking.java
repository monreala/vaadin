package org.example.model;

import java.util.Objects;

/**
 * A booking links a {@link Customer} to a {@link Vehicle} for a number of days.
 * <p>
 * Serialized form in the file database:
 * {@code BOOKING;<bookingId>;<customerId>;<vehicleRegNumber>;<rentDays>}
 */
public class Booking {

    private Integer bookingId;
    private Integer customerId;
    private String vehicleRegNumber;
    private int rentDays;

    public Booking() {
    }

    public Booking(Integer bookingId, Integer customerId, String vehicleRegNumber, int rentDays) {
        this.bookingId = bookingId;
        this.customerId = customerId;
        this.vehicleRegNumber = vehicleRegNumber;
        this.rentDays = rentDays;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public String getVehicleRegNumber() {
        return vehicleRegNumber;
    }

    public void setVehicleRegNumber(String vehicleRegNumber) {
        this.vehicleRegNumber = vehicleRegNumber;
    }

    public int getRentDays() {
        return rentDays;
    }

    public void setRentDays(int rentDays) {
        this.rentDays = rentDays;
    }

    public Booking copy() {
        return new Booking(bookingId, customerId, vehicleRegNumber, rentDays);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking other)) return false;
        return Objects.equals(bookingId, other.bookingId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(bookingId);
    }

    @Override
    public String toString() {
        return "Booking #" + bookingId;
    }
}
