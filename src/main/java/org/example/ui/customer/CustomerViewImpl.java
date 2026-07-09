package org.example.ui.customer;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.data.validator.IntegerRangeValidator;
import com.vaadin.flow.data.validator.StringLengthValidator;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.example.model.Customer;
import org.example.service.RentalService;
import org.example.ui.MainLayout;

import java.util.List;

/**
 * MVP <b>View</b> implementation for customers. This class is deliberately
 * "dumb": it only builds Vaadin components, forwards user gestures to the
 * {@link CustomerPresenter}, and exposes {@link CustomerView} methods the
 * presenter calls to update the screen.
 */
@Route(value = "customers", layout = MainLayout.class)
@PageTitle("Customers | Car Rental")
public class CustomerViewImpl extends VerticalLayout implements CustomerView {

    private final CustomerPresenter presenter;

    private final Grid<Customer> grid = new Grid<>(Customer.class, false);
    private final Binder<Customer> binder = new Binder<>(Customer.class);

    // Editor fields
    private final TextField fullName = new TextField("Full name");
    private final IntegerField age = new IntegerField("Age");
    private final IntegerField experience = new IntegerField("Driving experience (years)");
    private final VerticalLayout editor = new VerticalLayout();

    private Customer current;

    public CustomerViewImpl(RentalService service) {
        this.presenter = new CustomerPresenter(this, service);
        setSizeFull();
        addClassName("view-root");

        H2 title = new H2("Customers");
        title.addClassName("page-title");

        add(title, toolbar(), new HorizontalLayout(grid, editor) {{
            setSizeFull();
            setFlexGrow(2, grid);
            setFlexGrow(1, editor);
        }});

        configureGrid();
        configureEditor();
        closeEditor();

        presenter.init();
    }

    private HorizontalLayout toolbar() {
        Button add = new Button("Add customer", e -> presenter.addNew());
        add.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        return new HorizontalLayout(add);
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.addColumn(Customer::getId).setHeader("ID").setAutoWidth(true);
        grid.addColumn(Customer::getFullName).setHeader("Full name").setAutoWidth(true);
        grid.addColumn(Customer::getAge).setHeader("Age").setAutoWidth(true);
        grid.addColumn(Customer::getDrivingExperienceYears)
                .setHeader("Experience (yrs)").setAutoWidth(true);
        // Row selection tells the presenter to edit that customer.
        grid.asSingleSelect().addValueChangeListener(e -> presenter.edit(e.getValue()));
    }

    private void configureEditor() {
        editor.setPadding(false);
        editor.addClassName("editor-card");
        age.setStepButtonsVisible(true);
        experience.setStepButtonsVisible(true);

        // --- Data binding with validation (immediate client feedback) ---
        binder.forField(fullName)
                .asRequired("Full name is required")
                .withValidator(new StringLengthValidator(
                        "At least 2 characters", 2, 100))
                .bind(Customer::getFullName, Customer::setFullName);
        binder.forField(age)
                .asRequired("Age is required")
                .withValidator(new IntegerRangeValidator(
                        "Age must be between 18 and 100", 18, 100))
                .bind(Customer::getAge, Customer::setAge);
        binder.forField(experience)
                .asRequired("Experience is required")
                .withValidator(new IntegerRangeValidator(
                        "Experience cannot be negative", 0, 90))
                .bind(Customer::getDrivingExperienceYears, Customer::setDrivingExperienceYears);

        Button save = new Button("Save", e -> save());
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button delete = new Button("Delete", e -> presenter.delete(current));
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        Button cancel = new Button("Cancel", e -> closeEditor());

        editor.add(fullName, age, experience, new HorizontalLayout(save, delete, cancel));
    }

    private void save() {
        // writeBeanIfValid runs every Binder validator and only copies values
        // into the bean if they all pass — the presenter then applies the
        // deeper business rules from RentalService.
        if (binder.writeBeanIfValid(current)) {
            presenter.save(current);
        } else {
            showError("Please fix the highlighted fields.");
        }
    }

    // ---------------------------------------------------- CustomerView contract

    @Override
    public void setCustomers(List<Customer> customers) {
        grid.setItems(customers);
    }

    @Override
    public void editCustomer(Customer customer) {
        this.current = customer;
        binder.readBean(customer);
        editor.setVisible(true);
    }

    @Override
    public void closeEditor() {
        this.current = null;
        binder.readBean(null);
        editor.setVisible(false);
        grid.deselectAll();
    }

    @Override
    public void showError(String message) {
        Notification n = Notification.show(message, 4000, Notification.Position.TOP_CENTER);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    @Override
    public void showSuccess(String message) {
        Notification n = Notification.show(message, 2500, Notification.Position.TOP_CENTER);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }
}
