package com.technova.ems.exception;

/**
 * Thrown when an operation would create a duplicate employee record (FR-005).
 */
public class DuplicateEmployeeException extends Exception {
    public DuplicateEmployeeException(String message) {
        super(message);
    }
}
