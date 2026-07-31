package com.technova.ems.exception;

/**
 * Thrown when user-supplied input fails business validation rules (Sec. 9).
 */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
