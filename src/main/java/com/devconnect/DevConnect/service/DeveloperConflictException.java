package com.devconnect.DevConnect.service;

public class DeveloperConflictException extends RuntimeException {

    public DeveloperConflictException() {
        super("A developer with this email or phone number already exists");
    }
}
