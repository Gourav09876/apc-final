package com.example.demo;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

// @ControllerAdvice annotation isse ek global error handler banata hai.
@ControllerAdvice
public class GlobalExceptionHandler {

    // Yeh method sirf tabhi chalega jab InvalidFoodItemException throw hogi.
    @ExceptionHandler(InvalidFoodItemException.class)
    public String handleInvalidFoodItemException(InvalidFoodItemException ex, Model model) {
        // Exception se error message nikalo.
        String errorMessage = ex.getMessage();
        
        // Error message ko model mein add karo taaki HTML page use kar sake.
        model.addAttribute("errorMessage", errorMessage);
        
        // "error.html" page ko dikhao.
        return "error";
    }
}
