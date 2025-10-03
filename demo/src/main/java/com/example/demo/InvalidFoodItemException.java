package com.example.demo;

// Yeh hamari custom exception class hai.
public class InvalidFoodItemException extends RuntimeException {

    public InvalidFoodItemException(String message) {
        super(message);
    }
}