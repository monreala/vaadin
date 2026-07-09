package org.example.persistence;

import jakarta.annotation.PostConstruct;
import org.example.model.Booking;
import org.example.model.Category;
import org.example.model.Customer;
import org.example.model.Vehicle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * The whole "database" of the application: a single plain-text file whose lines
 * use the assignment's delimited format:
 *
 * <pre>
 *   CUSTOMER;&lt;id&gt;;&lt;fullName&gt;;&lt;age&gt;;&lt;drivingExperienceYears&gt;
 *   VEHICLE;&lt;regNumber&gt;;&lt;brand&gt;;&lt;model&gt;;&lt;category&gt;;&lt;baseDailyRate&gt;;&lt;mileageSinceLastService&gt;
 *   BOOKING;&lt;bookingId&gt;;&lt;customerId&gt;;&lt;vehicleRegNumber&gt;;&lt;rentDays&gt;
 * </pre>
 *
 * Blank lines and lines starting with {@code #} are treated as comments, so the
 * seed file is self-documenting and rows can be added by hand.
 * <p>
 * The store keeps the three entity lists in memory and rewrites the whole file
 * on every change. That is perfectly fine for a demo dataset and keeps the code
 * easy to read; a real system would use JDBC/JPA behind the same repository API.
 * <p>
 * All public methods are {@code synchronized} because Vaadin may service several
 * UI requests on different threads.
 */
@Component
public class FileDataStore {

    private static final Logger log = LoggerFactory.getLogger(FileDataStore.class);
    private static final String SEP = ";";

    private final Path file;

    private final List<Customer> customers = new ArrayList<>();
    private final List<Vehicle> vehicles = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();

    public FileDataStore(@Value("${app.data-file:data/rental-db.txt}") String dataFile) {
        this.file = Path.of(dataFile);
    }

    @PostConstruct
    public synchronized void init() {
        try {
            if (Files.notExists(file)) {
                if (file.getParent() != null) {
                    Files.createDirectories(file.getParent());
                }
                Files.writeString(file, seed(), StandardCharsets.UTF_8);
                log.info("Seeded new database file at {}", file.toAbsolutePath());
            }
            load();
            log.info("Loaded {} customers, {} vehicles, {} bookings from {}",
                    customers.size(), vehicles.size(), bookings.size(), file.toAbsolutePath());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not initialise data file " + file, e);
        }
    }

    // ---------------------------------------------------------------- reading

    public synchronized List<Customer> findCustomers() {
        List<Customer> copy = new ArrayList<>();
        customers.forEach(c -> copy.add(c.copy()));
        return copy;
    }

    public synchronized List<Vehicle> findVehicles() {
        List<Vehicle> copy = new ArrayList<>();
        vehicles.forEach(v -> copy.add(v.copy()));
        return copy;
    }

    public synchronized List<Booking> findBookings() {
        List<Booking> copy = new ArrayList<>();
        bookings.forEach(b -> copy.add(b.copy()));
        return copy;
    }

    // ---------------------------------------------------------------- writing

    /** Inserts or updates by identity (id / reg number / booking id). */
    public synchronized void saveCustomer(Customer c) {
        upsert(customers, c, e -> e.getId().equals(c.getId()));
        persist();
    }

    public synchronized void saveVehicle(Vehicle v) {
        upsert(vehicles, v, e -> e.getRegNumber().equalsIgnoreCase(v.getRegNumber()));
        persist();
    }

    public synchronized void saveBooking(Booking b) {
        upsert(bookings, b, e -> e.getBookingId().equals(b.getBookingId()));
        persist();
    }

    public synchronized void deleteCustomer(Integer id) {
        customers.removeIf(c -> c.getId().equals(id));
        persist();
    }

    public synchronized void deleteVehicle(String regNumber) {
        vehicles.removeIf(v -> v.getRegNumber().equalsIgnoreCase(regNumber));
        persist();
    }

    public synchronized void deleteBooking(Integer bookingId) {
        bookings.removeIf(b -> b.getBookingId().equals(bookingId));
        persist();
    }

    private <T> void upsert(List<T> list, T incoming, java.util.function.Predicate<T> matches) {
        for (int i = 0; i < list.size(); i++) {
            if (matches.test(list.get(i))) {
                list.set(i, incoming);
                return;
            }
        }
        list.add(incoming);
    }

    // ------------------------------------------------------------ (de)serialize

    private void load() throws IOException {
        customers.clear();
        vehicles.clear();
        bookings.clear();
        for (String raw : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] p = line.split(SEP, -1);
            try {
                switch (p[0]) {
                    case "CUSTOMER" -> customers.add(new Customer(
                            Integer.parseInt(p[1].trim()),
                            p[2].trim(),
                            Integer.parseInt(p[3].trim()),
                            Integer.parseInt(p[4].trim())));
                    case "VEHICLE" -> vehicles.add(new Vehicle(
                            p[1].trim(),
                            p[2].trim(),
                            p[3].trim(),
                            Category.valueOf(p[4].trim().toUpperCase()),
                            Double.parseDouble(p[5].trim()),
                            Integer.parseInt(p[6].trim())));
                    case "BOOKING" -> bookings.add(new Booking(
                            Integer.parseInt(p[1].trim()),
                            Integer.parseInt(p[2].trim()),
                            p[3].trim(),
                            Integer.parseInt(p[4].trim())));
                    default -> log.warn("Ignoring unknown record type: {}", line);
                }
            } catch (RuntimeException ex) {
                log.warn("Skipping malformed line '{}': {}", line, ex.getMessage());
            }
        }
    }

    private void persist() {
        StringBuilder sb = new StringBuilder();
        sb.append("# Car Rental database. Format:\n");
        sb.append("# CUSTOMER;<id>;<fullName>;<age>;<drivingExperienceYears>\n");
        sb.append("# VEHICLE;<regNumber>;<brand>;<model>;<category>;<baseDailyRate>;<mileageSinceLastService>\n");
        sb.append("# BOOKING;<bookingId>;<customerId>;<vehicleRegNumber>;<rentDays>\n\n");
        for (Customer c : customers) {
            sb.append(String.join(SEP, "CUSTOMER",
                    String.valueOf(c.getId()), c.getFullName(),
                    String.valueOf(c.getAge()), String.valueOf(c.getDrivingExperienceYears()))).append('\n');
        }
        for (Vehicle v : vehicles) {
            sb.append(String.join(SEP, "VEHICLE",
                    v.getRegNumber(), v.getBrand(), v.getModel(), v.getCategory().name(),
                    trimNumber(v.getBaseDailyRate()), String.valueOf(v.getMileageSinceLastService()))).append('\n');
        }
        for (Booking b : bookings) {
            sb.append(String.join(SEP, "BOOKING",
                    String.valueOf(b.getBookingId()), String.valueOf(b.getCustomerId()),
                    b.getVehicleRegNumber(), String.valueOf(b.getRentDays()))).append('\n');
        }
        try {
            Files.writeString(file, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not persist data file " + file, e);
        }
    }

    /** Prints 45.0 as "45" but keeps 45.5, so the file stays tidy. */
    private static String trimNumber(double d) {
        if (d == Math.floor(d) && !Double.isInfinite(d)) {
            return String.valueOf((long) d);
        }
        return String.valueOf(d);
    }

    private static String seed() {
        return """
                # Car Rental database. Format:
                # CUSTOMER;<id>;<fullName>;<age>;<drivingExperienceYears>
                # VEHICLE;<regNumber>;<brand>;<model>;<category>;<baseDailyRate>;<mileageSinceLastService>
                # BOOKING;<bookingId>;<customerId>;<vehicleRegNumber>;<rentDays>

                CUSTOMER;1;Alice Johnson;34;12
                CUSTOMER;2;Bob Smith;22;3
                CUSTOMER;3;Carla Mendez;28;6
                CUSTOMER;4;David Lee;19;1

                VEHICLE;AA-1001;Toyota;Corolla;ECONOMY;35;4200
                VEHICLE;AA-1002;Volkswagen;Golf;STANDARD;45;9800
                VEHICLE;AA-1003;Ford;Kuga;SUV;70;16500
                VEHICLE;AA-1004;Mercedes;E-Class;LUXURY;140;3000
                VEHICLE;AA-1005;Renault;Trafic;VAN;90;12000
                VEHICLE;AA-1006;Skoda;Octavia;STANDARD;48;800

                BOOKING;1;1;AA-1004;5
                BOOKING;2;3;AA-1002;3
                BOOKING;3;1;AA-1001;10
                BOOKING;4;2;AA-1006;2
                """;
    }
}
