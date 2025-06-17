package it.lucianofilippucci.techbazaar.helpers.exceptions;

public class LoginRequiredException extends RuntimeException {
    public LoginRequiredException(String message) {
        super(message);
    }
}
