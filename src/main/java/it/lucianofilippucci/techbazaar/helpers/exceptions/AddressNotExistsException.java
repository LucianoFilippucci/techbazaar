package it.lucianofilippucci.techbazaar.helpers.exceptions;

public class AddressNotExistsException extends RuntimeException {
    public AddressNotExistsException(String message) {
        super(message);
    }
}
