package org.example.ui.booking;

import org.example.model.Booking;
import org.example.model.Customer;
import org.example.model.Vehicle;

import java.util.List;

/** MVP View contract for the bookings screen. */
public interface BookingView {

    void setBookings(List<BookingRow> rows);

    /** Populate the customer/vehicle choosers in the editor. */
    void setChoices(List<Customer> customers, List<Vehicle> vehicles);

    void editBooking(Booking booking);

    void closeEditor();

    void showError(String message);

    void showSuccess(String message);
}
