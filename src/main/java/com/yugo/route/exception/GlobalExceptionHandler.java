package com.yugo.route.exception;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse() {
                    @Override
                    public HttpStatusCode getStatusCode() {
                        return HttpStatus.NOT_FOUND;
                    }

                    @Override
                    public ProblemDetail getBody() {
                        return ProblemDetail.forStatusAndDetail(
                                HttpStatus.NOT_FOUND, ex.getMessage());
                    }
                });
    }
    @ExceptionHandler(NullValueException.class)
    public ResponseEntity<ErrorResponse> handleNullValue(NullValueException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse() {
                    @Override
                    public HttpStatusCode getStatusCode() {
                        return HttpStatus.BAD_REQUEST;
                    }

                    @Override
                    public ProblemDetail getBody() {
                        return ProblemDetail.forStatusAndDetail(
                                HttpStatus.BAD_REQUEST, ex.getMessage());
                    }
                });
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse() {
                    @Override
                    public HttpStatusCode getStatusCode() {
                        return HttpStatus.INTERNAL_SERVER_ERROR;
                    }

                    @Override
                    public ProblemDetail getBody() {
                        return ProblemDetail.forStatusAndDetail(
                                HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred: " + ex.getMessage());
                    }
                });
    }



    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        List<String> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());

        return ResponseEntity.badRequest()
                .body(new ErrorResponse() {
                    @Override
                    public HttpStatusCode getStatusCode() {
                        return HttpStatus.BAD_REQUEST;
                    }

                    @Override
                    public ProblemDetail getBody() {
                        return ProblemDetail.forStatusAndDetail(
                                HttpStatus.BAD_REQUEST, "Validation failed: " + String.join(", ", errors));
                    }
                });
    }
}


