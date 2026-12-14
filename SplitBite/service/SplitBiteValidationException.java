package service;

// A simple checked exception for SplitBite-specific validation errors.
public class SplitBiteValidationException extends Exception {
    public SplitBiteValidationException(String message) {
        super(message);
    }
}
