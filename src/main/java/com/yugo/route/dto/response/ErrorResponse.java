package com.yugo.route.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.http.HttpStatus;

import java.util.List;

@Data
@AllArgsConstructor
class ErrorResponse {
    private int status;
    private String message;
    private List<String> errors;

    public ErrorResponse(HttpStatus status, String message) {
        this(status.value(), message, null);
    }
}
