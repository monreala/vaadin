package org.example.service;

import org.example.model.Booking;
import org.example.model.Category;
import org.example.model.Customer;
import org.example.model.Vehicle;
import org.example.persistence.FileDataStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the business rules. Because the rules live in
 * {@link RentalService} (not in the Vaadin view), they can be tested with a
 * plain file store and no UI at all — the core benefit of the MVP split.
 */
class RentalServiceTest {

    private RentalService service;

    @BeforeEach
    void setUp(@TempDir Path tmp) {
        FileDataStore store = new FileDataStore(tmp.resolve("db.txt").toString());
        // @PostConstruct isn't run outside Spring, so trigger it via reflection-free init:
        store.init();
        service = new RentalService(store);
    }

    @Test
    void seedDataIsLoaded() {
        assertEquals(4, service.findCustomers().size());
        assertEquals(6, service.findVehicles().size());
        assertEquals(4, service.findBookings().size());
    }

    @Test
    void rejectsUnderageCustomer() {
        Customer c = new Customer(null, "Teen Driver", 16, 0);
        ValidationException ex = assertThrows(ValidationException.class, () -> service.saveCustomer(c));
        assertTrue(ex.getMessage().contains("18"));
    }

    @Test
    void rejectsImpossibleExperience() {
        Customer c = new Customer(null, "Too Experienced", 20, 10); // 20 - 16 = 4 max
        assertThrows(ValidationException.class, () -> service.saveCustomer(c));
    }

    @Test
    void assignsIncrementingCustomerId() {
        Customer c = new Customer(null, "New Person", 30, 5);
        service.saveCustomer(c);
        assertNotNull(c.getId());
        assertEquals(5, c.getId());
    }

    @Test
    void cannotBookVehicleThatIsDueForService() {
        // AA-1003 (Ford Kuga) has 16 500 km since service -> due.
        Booking b = new Booking(null, 1, "AA-1003", 3);
        ValidationException ex = assertThrows(ValidationException.class, () -> service.saveBooking(b));
        assertTrue(ex.getMessage().toLowerCase().contains("service"));
    }

    @Test
    void luxuryRequiresExperiencedAdult() {
        // Customer 4 (David Lee) is 19 with 1 year experience; Luxury needs age >= 25.
        Booking b = new Booking(null, 4, "AA-1004", 2);
        assertThrows(ValidationException.class, () -> service.saveBooking(b));
    }

    @Test
    void cannotDoubleBookAVehicle() {
        // AA-1002 is already booked (booking #2). Booking it again must fail.
        Booking b = new Booking(null, 2, "AA-1002", 2);
        assertThrows(ValidationException.class, () -> service.saveBooking(b));
    }

    @Test
    void appliesLongRentalDiscount() {
        // AA-1001 economy, €35/day. Book customer 2 for 10 days -> 10% off.
        service.saveVehicle(new Vehicle("ZZ-9999", "Kia", "Rio", Category.ECONOMY, 40, 100));
        Booking b = new Booking(null, 2, "ZZ-9999", 10);
        service.saveBooking(b);
        assertEquals(40 * 10 * 0.9, service.totalPrice(b), 0.001);
    }

    @Test
    void cannotDeleteCustomerWithBookings() {
        assertThrows(ValidationException.class, () -> service.deleteCustomer(1));
    }
}
