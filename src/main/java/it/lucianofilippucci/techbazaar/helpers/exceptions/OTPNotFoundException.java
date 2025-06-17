package it.lucianofilippucci.techbazaar.helpers.exceptions;

public class OTPNotFoundException extends RuntimeException {
    public OTPNotFoundException(String message) {
        super(message);
    }
}
