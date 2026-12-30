package com.example.hr_management_system.exception;

import com.example.hr_management_system.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    //404 - Employee Not Found
    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEmployeeNotFoundException(
            EmployeeNotFoundException exception, HttpServletRequest request ) {
        return buildResponse(HttpStatus.NOT_FOUND, exception.getMessage(),request);
    }


    //404 - Department Not Found
    @ExceptionHandler(DepartmentNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleDepartmentNotFoundException(
            DepartmentNotFoundException exception, HttpServletRequest request ) {

        return buildResponse(HttpStatus.NOT_FOUND, exception.getMessage(), request);
    }


    //409 - Duplicate Email Exception
    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateEmailException(
            DuplicateEmailException exception, HttpServletRequest request ) {

        return buildResponse(HttpStatus.CONFLICT, exception.getMessage(), request);
    }


    //409 - Duplicate Department Exception
    @ExceptionHandler(DuplicateDepartmentException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateDepartmentException(
            DuplicateDepartmentException exception, HttpServletRequest request ) {

        return buildResponse(HttpStatus.CONFLICT, exception.getMessage(), request);
    }

    //409 - Department Has Employee Exception
    @ExceptionHandler(DepartmentHasEmployeesException.class)
    public ResponseEntity<ErrorResponse> handleDepartmentHasEmployeeException(
            DepartmentHasEmployeesException exception, HttpServletRequest request ) {

        return buildResponse(HttpStatus.CONFLICT, exception.getMessage(), request );
    }

    //400 - Validation Error
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationError(
            MethodArgumentNotValidException exception, HttpServletRequest request ) {

        String message = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst().orElse("Invalid value");

        return buildResponse(HttpStatus.BAD_REQUEST, message, request);
    }

    //400 - Invalid Request Data
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequestDataException(
            IllegalArgumentException exception, HttpServletRequest request ) {

        return buildResponse(HttpStatus.BAD_REQUEST, exception.getMessage(), request);
    }

    //400 - Invalid Request Body
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException exception, HttpServletRequest request ) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Invalid Request Body", request);
    }


    //500 - Internal Server Error
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleInternalServerErrorException(
            Exception exception, HttpServletRequest request ) {

        logger.error("unexpected error. Method: {}, URI: {}", request.getMethod(),
                request.getRequestURI(), exception);

        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred."+
                " Please try again later" , request );
    }
    //401 - Unauthorized
    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            Exception ex, HttpServletRequest request) {
        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(),
                401,
                "Unauthorized",
                "Invalid email or password",
                request.getRequestURI() );
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }


    //Common method to create consistent error response
    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status, String message, HttpServletRequest request) {

        ErrorResponse response = new ErrorResponse (
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                request.getRequestURI() );

        return ResponseEntity.status(status).body(response);
    }
}
