package org.example.ui.customer;

import org.example.model.Customer;
import org.example.service.RentalService;
import org.example.service.ValidationException;

/**
 * MVP <b>Presenter</b> for the customers screen.
 * <p>
 * Holds the application logic that reacts to user gestures reported by the
 * view, delegates the real work to {@link RentalService}, and then pushes the
 * result back through the {@link CustomerView} interface. It contains no Vaadin
 * code, so it can be tested with a fake {@code CustomerView}.
 */
public class CustomerPresenter {

    private final CustomerView view;
    private final RentalService service;

    public CustomerPresenter(CustomerView view, RentalService service) {
        this.view = view;
        this.service = service;
    }

    /** Called when the view is shown: load the data. */
    public void init() {
        refresh();
    }

    public void addNew() {
        view.editCustomer(new Customer());
    }

    public void edit(Customer customer) {
        if (customer == null) {
            view.closeEditor();
        } else {
            // Edit a copy so cancelling doesn't mutate the grid's row.
            view.editCustomer(customer.copy());
        }
    }

    public void save(Customer customer) {
        try {
            boolean isNew = customer.getId() == null;
            service.saveCustomer(customer);
            view.showSuccess(isNew ? "Customer added." : "Customer updated.");
            view.closeEditor();
            refresh();
        } catch (ValidationException ex) {
            view.showError(ex.getMessage());
        }
    }

    public void delete(Customer customer) {
        try {
            service.deleteCustomer(customer.getId());
            view.showSuccess("Customer deleted.");
            view.closeEditor();
            refresh();
        } catch (ValidationException ex) {
            view.showError(ex.getMessage());
        }
    }

    private void refresh() {
        view.setCustomers(service.findCustomers());
    }
}
