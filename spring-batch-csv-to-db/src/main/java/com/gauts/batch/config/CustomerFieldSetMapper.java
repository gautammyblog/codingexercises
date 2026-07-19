package com.gauts.batch.config;

import com.gauts.batch.model.Customer;
import org.springframework.batch.item.file.mapping.FieldSetMapper;
import org.springframework.batch.item.file.transform.FieldSet;
import org.springframework.validation.BindException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Maps a raw CSV {@link FieldSet} onto a {@link Customer}.
 *
 * <p>Written by hand rather than via {@code BeanWrapperFieldSetMapper} so that a bad
 * date/number in a single row raises a clear {@link IllegalArgumentException}. The
 * {@link org.springframework.batch.item.file.FlatFileItemReader} wraps that in a
 * {@link org.springframework.batch.item.file.FlatFileParseException} (line number and
 * raw input included), which the step's skip policy is configured to tolerate.
 */
public class CustomerFieldSetMapper implements FieldSetMapper<Customer> {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;

    @Override
    public Customer mapFieldSet(FieldSet fieldSet) throws BindException {
        Customer customer = new Customer();
        customer.setCustomerId(trim(fieldSet.readString("customer_id")));
        customer.setFirstName(trim(fieldSet.readString("first_name")));
        customer.setLastName(trim(fieldSet.readString("last_name")));
        customer.setEmail(trim(fieldSet.readString("email")));
        customer.setGender(trim(fieldSet.readString("gender")));
        customer.setDateOfBirth(parseDate(fieldSet.readString("date_of_birth")));
        customer.setPhoneNumber(trim(fieldSet.readString("phone_number")));
        customer.setAddressLine(trim(fieldSet.readString("address_line")));
        customer.setCity(trim(fieldSet.readString("city")));
        customer.setState(trim(fieldSet.readString("state")));
        customer.setZipCode(trim(fieldSet.readString("zip_code")));
        customer.setCountry(trim(fieldSet.readString("country")));
        customer.setCompany(trim(fieldSet.readString("company")));
        customer.setJobTitle(trim(fieldSet.readString("job_title")));
        customer.setSalary(parseSalary(fieldSet.readString("salary")));
        return customer;
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }

    private static LocalDate parseDate(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(raw.trim(), DATE_FORMAT);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid date_of_birth value: '" + raw + "'", ex);
        }
    }

    private static BigDecimal parseSalary(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(raw.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid salary value: '" + raw + "'", ex);
        }
    }
}
