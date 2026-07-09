# Car Rental — Vaadin MVP demo

A small but carefully structured **car‑rental booking** web app built with
**Vaadin 24 (Flow)** and **Spring Boot 3**, implementing the classic
**Model‑View‑Presenter (MVP)** architecture and reading/writing a plain‑text
file "database" in the exact delimited format required by the assignment.

The goal is to demonstrate, on a reviewable scale:

* creating and modifying Vaadin **views** and **UI elements**,
* **data binding** with `Binder` + validation,
* a clean **MVP** separation between UI and business logic,
* interacting with a **database** (here a file store behind a repository),
* a few **charts** on a dashboard.

---

## 1. How to run

Requirements: **JDK 17+** (built and tested with JDK 21) and Maven (a Maven
wrapper `mvnw` is included).

```bash
# development mode (hot reload, opens the browser automatically)
mvn spring-boot:run
```

Then open <http://localhost:8080>.

On first start Vaadin downloads a local Node/Vite toolchain and builds the
frontend — this takes a couple of minutes once, then it is cached.

```bash
# run the business-logic unit tests
mvn test

# optimized production build (bundled frontend, no dev server)
mvn -Pproduction package
java -jar target/car-rental-mvp-1.0-SNAPSHOT.jar
```

The "database" file is created and seeded automatically on first run at
`data/rental-db.txt` (see §4).

---

## 2. What the app does

Four screens, reachable from the left drawer:

| Screen | Route | Purpose |
|--------|-------|---------|
| **Dashboard** | `/` | KPI cards + 3 bar charts (revenue/bookings by category, fleet status) |
| **Customers** | `/customers` | List + add/edit/delete customers |
| **Vehicles** | `/vehicles` | List + add/edit/delete fleet vehicles, with a live "service due" status |
| **Bookings** | `/bookings` | Create bookings linking a customer to a vehicle, with a live price estimate |

### Business rules (all enforced in `RentalService`)

**Customers**
* Full name ≥ 2 characters.
* Age between 18 and 100.
* Driving experience cannot be negative and cannot exceed `age − 16`
  (you can't have driven before the legal age).
* A customer with existing bookings cannot be deleted.

**Vehicles**
* Registration number is required and unique (it is the identity).
* Brand, model and category are required.
* Base daily rate must be positive; mileage cannot be negative.
* A vehicle whose mileage since last service reaches **15 000 km** is flagged
  *Service due* and is **not rentable** until serviced.
* A vehicle that appears in a booking cannot be deleted.

**Bookings**
* Customer and vehicle must exist.
* Rent duration between 1 and 60 days.
* The vehicle must not be *service due*.
* Category gating — a customer must meet the minimum **age** and **driving
  experience** of the vehicle's category:

  | Category | Min age | Min experience |
  |----------|:-------:|:--------------:|
  | Economy  | 18 | 0 |
  | Standard | 18 | 1 |
  | SUV / Van| 21 | 2 |
  | Luxury   | 25 | 3 |

* A vehicle can only be in **one** booking at a time (no double‑booking).
* **Pricing:** `baseDailyRate × rentDays`, with a **10 % discount** for rentals
  of 7 days or more. The booking editor shows this estimate live.

---

## 3. Architecture (MVP)

The app follows **Model‑View‑Presenter** as described in the
[Vaadin advanced architecture guide](https://vaadin.com/docs/latest/architecture).

```
            ┌─────────────┐        user gestures        ┌──────────────┐
            │  View (impl)│ ──────────────────────────▶ │  Presenter   │
            │  Vaadin UI  │ ◀────────────────────────── │  (no Vaadin) │
            └─────────────┘   updates via View interface └──────┬───────┘
                                                                │ calls
                                                         ┌──────▼───────┐
                                                         │ RentalService│  business rules
                                                         └──────┬───────┘
                                                                │
                                                         ┌──────▼───────┐
                                                         │ FileDataStore│  the "database"
                                                         └──────────────┘
```

Each screen is a **triple**:

* **`XView` (interface)** — the contract of what the screen can *show* and which
  gestures it reports. This is the seam between UI and logic.
* **`XViewImpl` (class)** — the *passive* Vaadin view. It only builds components,
  forwards clicks/selections to the presenter, and implements the `XView`
  methods the presenter calls back. It contains **no business logic**.
* **`XPresenter` (class)** — reacts to gestures, calls `RentalService`, and
  pushes results back through the `XView` interface. It has **no Vaadin
  imports**, which is exactly why it is unit‑testable.

Layers:

```
org.example
├── model/         Customer, Vehicle, Booking, Category         (the Model)
├── persistence/   FileDataStore                                (repository over the file DB)
├── service/       RentalService, ValidationException           (all business rules)
└── ui/
    ├── MainLayout                         AppLayout frame + navigation
    ├── components/  StatCard, BarChart     reusable custom UI components
    ├── dashboard/   DashboardView / …Impl / …Presenter
    ├── customer/    CustomerView / …Impl / …Presenter
    ├── vehicle/     VehicleView  / …Impl / …Presenter
    └── booking/     BookingView  / …Impl / …Presenter  (+ BookingRow DTO)
```

**Why the split matters:** because the rules live in `RentalService` and the
presenter talks only to the `XView` interface, `RentalServiceTest`
(`mvn test`, 9 tests) exercises every rule with a temp file and **no browser**.
The view stays dumb; the presenter is portable; the rules have a single home.

---

## 4. The "database" (file store)

There is no SQL engine — the whole dataset is one UTF‑8 text file whose lines use
the assignment's delimited format. Blank lines and `#` comments are ignored, so
the file is self‑documenting and you can add rows by hand:

```
# CUSTOMER;<id>;<fullName>;<age>;<drivingExperienceYears>
# VEHICLE;<regNumber>;<brand>;<model>;<category>;<baseDailyRate>;<mileageSinceLastService>
# BOOKING;<bookingId>;<customerId>;<vehicleRegNumber>;<rentDays>

CUSTOMER;1;Alice Johnson;34;12
VEHICLE;AA-1004;Mercedes;E-Class;LUXURY;140;3000
BOOKING;1;1;AA-1004;5
```

`FileDataStore` (a Spring `@Component`):

* loads all lines into in‑memory lists on startup (`@PostConstruct`),
* parses each line by its `CUSTOMER` / `VEHICLE` / `BOOKING` prefix (malformed
  lines are skipped with a warning),
* on every change **upserts** the entity (by id / reg number / booking id) and
  **rewrites the whole file**,
* returns *defensive copies* so the UI can never mutate the store by accident,
* is fully `synchronized` (Vaadin may use several request threads).

It exposes a small repository‑style API (`findCustomers`, `saveVehicle`,
`deleteBooking`, …). Swapping it for a JDBC/JPA implementation would not require
touching the services, presenters or views — that is the point of the layering.

Location is configurable in `application.properties` via `app.data-file`.

---

## 5. Vaadin concepts used (a guided tour for the review)

Everything below is standard **Vaadin Flow** — you write the UI in Java and
Vaadin renders it as web components in the browser, syncing state over a
server‑side session.

* **Routing & layout** — `@Route("customers", layout = MainLayout.class)` maps a
  URL to a view rendered inside `MainLayout`. `MainLayout extends AppLayout`
  provides the navbar + drawer; navigation uses `SideNav`/`SideNavItem`.
  `@PageTitle` sets the browser tab title.

* **Building UI from components** — views compose Vaadin components in Java:
  `VerticalLayout`, `HorizontalLayout`, `FlexLayout`, `Grid`, `TextField`,
  `IntegerField`, `NumberField`, `ComboBox`, `Button`, `Notification`, `Span`,
  `H2`. Buttons take lambda listeners: `new Button("Save", e -> save())`.

* **`Grid`** — the data table. Columns are defined with value providers
  (`grid.addColumn(Customer::getFullName)`), and a **component column**
  (`addComponentColumn`) renders the coloured *Available / Service due* badge.
  Row selection is an event:
  `grid.asSingleSelect().addValueChangeListener(e -> presenter.edit(e.getValue()))`.

* **Data binding (`Binder`)** — the heart of the forms. A `Binder<Customer>`
  binds each field to a bean property **and attaches validators**:

  ```java
  binder.forField(age)
        .asRequired("Age is required")
        .withValidator(new IntegerRangeValidator("18–100", 18, 100))
        .bind(Customer::getAge, Customer::setAge);
  ```

  `binder.readBean(entity)` loads values into the fields; `writeBeanIfValid(entity)`
  runs all validators and only copies values back if they pass, showing inline
  error messages otherwise. The booking form additionally uses **converters**
  (`withConverter`) to bind a `ComboBox<Customer>` to the `customerId` field and
  a `ComboBox<Vehicle>` to the `vehicleRegNumber` field.

  **Two validation layers on purpose:** `Binder` gives instant, field‑level
  feedback in the browser; `RentalService` re‑checks the deeper cross‑entity
  rules server‑side (the single source of truth). The presenter turns a service
  `ValidationException` into a red `Notification`.

* **Custom components** — `StatCard` and `BarChart` extend `Div` and are styled
  by the theme. `BarChart` renders a dependency‑free horizontal bar chart from
  plain `Div`/`Span` elements (so the project builds with **no commercial
  add‑on**); it could be swapped for the Vaadin Charts `Chart` component if a Pro
  licence is available.

* **Theming** — `@Theme("carrental")` activates
  `frontend/themes/carrental/styles.css`, which tweaks Lumo CSS custom
  properties (primary colour, radii) and styles the cards/charts.

* **`@Push`** — enables server‑to‑client updates over a websocket (used here so
  UI updates always reach the browser reliably).

* **Spring integration** — `vaadin-spring-boot-starter` makes each `…Impl` view a
  Spring‑managed bean, so `RentalService` is **constructor‑injected**. The
  presenter is a plain object the view creates in its constructor
  (`new CustomerPresenter(this, service)`) — keeping the presenter free of any
  framework dependency.

---

## 6. Suggested review walkthrough / talking points

1. **Show the MVP triple** for Customers — trace a click from `CustomerViewImpl`
   → `CustomerPresenter` → `RentalService` → `FileDataStore` and back.
2. **Trigger validations:** try age 15, or 20 years’ experience at age 20 — see
   the inline `Binder` error vs. the service `Notification`.
3. **Category gating:** try booking the *Luxury* Mercedes for the 19‑year‑old
   David Lee — rejected.
4. **Service rule:** the Ford Kuga (16 500 km) shows *Service due* and can't be
   booked; lower its mileage and it becomes bookable.
5. **Double‑booking:** try to book an already‑booked vehicle — rejected.
6. **Discount:** book any car for ≥ 7 days and watch the live estimate drop 10 %.
7. **Persistence:** open `data/rental-db.txt`, see the delimited lines change as
   you edit in the UI; restart the app and the data is still there.
8. **Tests:** `mvn test` — the same rules verified without a browser.

---

## 7. Possible extensions

* Real database (JDBC/JPA) behind the same repository API.
* Booking date ranges + calendar‑based availability.
* Authentication (Spring Security + Vaadin login).
* Vaadin Charts (Pro) in place of the hand‑rolled `BarChart`.
