package com.gauts.batch.processor;

import com.gauts.batch.model.Customer;
import org.springframework.batch.item.ItemProcessor;

/**
 * Normalizes free-text fields before validation/persistence: emails are
 * lower-cased, country/state codes are upper-cased.
 */
public class NormalizingItemProcessor implements ItemProcessor<Customer, Customer> {

    @Override
    public Customer process(Customer customer) {
        if (customer.getEmail() != null) {
            customer.setEmail(customer.getEmail().toLowerCase());
        }
        if (customer.getCountry() != null) {
            customer.setCountry(customer.getCountry().toUpperCase());
        }
        if (customer.getState() != null) {
            customer.setState(customer.getState().toUpperCase());
        }
        return customer;
    }
}
