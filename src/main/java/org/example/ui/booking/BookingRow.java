package org.example.ui.booking;

import org.example.model.Booking;

/**
 * A flattened, display-ready view of a {@link Booking}: the presenter resolves
 * the customer name, vehicle description and total price so the (Vaadin) view
 * never has to call the service to render the grid.
 */
public record BookingRow(
        Booking booking,
        String customerName,
        String vehicleDesc,
        String category,
        int rentDays,
        double totalPrice) {
}
