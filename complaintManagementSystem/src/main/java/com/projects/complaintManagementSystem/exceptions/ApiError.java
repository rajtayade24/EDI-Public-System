package com.projects.complaintManagementSystem.exceptions;

import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
public class ApiError {

    private LocalDateTime timeStamp;
    private String message;
    private String cause;
    private HttpStatus statusCode;
    private String path;

    public ApiError(String err, HttpStatus status) {
        this.message = err;
        this.statusCode = status;
        this.timeStamp = LocalDateTime.now();
    }

    public ApiError(String err, String cause, HttpStatus status) {
        this.message = err;
        this.cause = cause;
        this.statusCode = status;
        this.timeStamp = LocalDateTime.now();
    }

    public ApiError(String err, HttpStatus status, String path) {
        this.message = err;
        this.statusCode = status;
        this.path = path;
        this.timeStamp = LocalDateTime.now();
    }
}