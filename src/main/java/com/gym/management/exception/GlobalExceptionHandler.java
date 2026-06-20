package com.gym.management.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public Object handleResourceNotFoundException(ResourceNotFoundException ex, jakarta.servlet.http.HttpServletRequest request) {
        if (request.getRequestURI().contains("/api/")) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Not Found");
            response.put("message", ex.getMessage());
            response.put("status", HttpStatus.NOT_FOUND.value());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } else {
            ModelAndView modelAndView = new ModelAndView("error/404");
            modelAndView.addObject("message", ex.getMessage());
            return modelAndView;
        }
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public Object handleDuplicateResourceException(DuplicateResourceException ex, jakarta.servlet.http.HttpServletRequest request) {
        if (request.getRequestURI().contains("/api/")) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Conflict");
            response.put("message", ex.getMessage());
            response.put("status", HttpStatus.CONFLICT.value());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        } else {
            ModelAndView modelAndView = new ModelAndView("error/error");
            modelAndView.addObject("message", ex.getMessage());
            modelAndView.addObject("status", HttpStatus.CONFLICT.value());
            return modelAndView;
        }
    }

    @ExceptionHandler(Exception.class)
    public Object handleGenericException(Exception ex, jakarta.servlet.http.HttpServletRequest request) {
        if (request.getRequestURI().contains("/api/")) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", "Internal Server Error");
            response.put("message", ex.getMessage());
            response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        } else {
            ModelAndView modelAndView = new ModelAndView("error/error");
            modelAndView.addObject("message", "An error occurred: " + ex.getMessage());
            modelAndView.addObject("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
            return modelAndView;
        }
    }

}
