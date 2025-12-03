package com.example.demo.exception;

import com.example.demo.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(CustomExceptions.EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleEmailAlreadyExists(CustomExceptions.EmailAlreadyExistsException e) {
        ErrorResponse error = new ErrorResponse(e.getMessage(), 400);
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CustomExceptions.ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(CustomExceptions.ResourceNotFoundException e) {
        ErrorResponse error = new ErrorResponse(e.getMessage(), 404);
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(CustomExceptions.LoginUserNotFoundException.class)
        public ResponseEntity<ErrorResponse>handleUserNotFound(Exception e){
            ErrorResponse error = new ErrorResponse(e.getMessage(),401);
            return new ResponseEntity<>(error, HttpStatus.UNAUTHORIZED);
        }


}
