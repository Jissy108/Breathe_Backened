package com.example.Breathe.exception;

public class ResourceNotFoundException extends RuntimeException{
    public ResourceNotFoundException(String mssg) {
        super(mssg);
    }
}
