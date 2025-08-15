package com.ufv.dis.p7.api;

import org.springframework.http.HttpStatus;

public class ApiError {
    private String message;
    private int status;

    public ApiError(String message, HttpStatus status) {
        this.message = message;
        this.status = status.value();
    }

    public String getMessage() { return message; }
    public int getStatus() { return status; }
}
