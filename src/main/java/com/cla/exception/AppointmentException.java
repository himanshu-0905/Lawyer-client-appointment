package com.cla.exception;

public class AppointmentException extends RuntimeException {
    public AppointmentException(String message) {
        super(message);
    }
}