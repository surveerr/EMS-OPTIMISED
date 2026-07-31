package com.technova.ems.exception;

/**
 * Thrown when a requested employee record does not exist (FR-006, FR-007, FR-008, FR-009).
 */
public class EmployeeNotFoundException extends Exception {
    public EmployeeNotFoundException(String message) {
        super(message);
    }
}
