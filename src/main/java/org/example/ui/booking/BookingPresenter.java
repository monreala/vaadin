package org.example.ui.booking;

import org.example.model.Booking;
import org.example.model.Customer;
import org.example.model.Vehicle;
import org.example.service.RentalService;
import org.example.service.ValidationException;

import java.util.List;

/** MVP Presenter for the bookings screen. */
public class BookingPresenter {

    private final BookingView view;
    private final RentalService service;

    public BookingPresenter(BookingView view, RentalService service) {
        this.view = view;
        this.service = service;
    }

    public void init() {
        view.setChoices(service.findCustomers(), service.findVehicles());
        refresh();
    }

    public void addNew() {
        view.editBooking(new Booking());
    }

    public void edit(Booking booking) {
        if (booking == null) {
            view.closeEditor();
        } else {
            view.editBooking(booking.copy());
        }
    }

    public void save(Booking booking) {
        try {
            boolean isNew = booking.getBookingId() == null;
            service.saveBooking(booking);
            view.showSuccess(isNew ? "Booking created." : "Booking updated.");
            view.closeEditor();
            refresh();
        } catch (ValidationException ex) {
            view.showError(ex.getMessage());
        }
    }

    /** Price the given vehicle/days combination without persisting anything. */
    public double previewPrice(String vehicleRegNumber, int rentDays) {
        Booking probe = new Booking(null, null, vehicleRegNumber, rentDays);
        return service.totalPrice(probe);
    }

    public void delete(Booking booking) {
        service.deleteBooking(booking.getBookingId());
        view.showSuccess("Booking deleted.");
        view.closeEditor();
        refresh();
    }

    private void refresh() {
        List<BookingRow> rows = service.findBookings().stream()
                .map(this::toRow)
                .toList();
        view.setBookings(rows);
        // Keep the choosers in sync in case vehicles/customers changed elsewhere.
        view.setChoices(service.findCustomers(), service.findVehicles());
    }

    private BookingRow toRow(Booking b) {
        String customerName = service.findCustomer(b.getCustomerId())
                .map(Customer::getFullName).orElse("#" + b.getCustomerId() + " (missing)");
        Vehicle v = service.findVehicle(b.getVehicleRegNumber()).orElse(null);
        String vehicleDesc = v != null ? v.toString() : b.getVehicleRegNumber() + " (missing)";
        String category = v != null ? v.getCategory().getLabel() : "-";
        return new BookingRow(b, customerName, vehicleDesc, category,
                b.getRentDays(), service.totalPrice(b));
    }
}
