package com.technova.ems.exception;

/**
 * Thrown when the in-memory employee array has reached its fixed capacity (Sec. 10.1).
 */
public class StorageFullException extends Exception {
    public StorageFullException(String message) {
        super(message);
    }
}
