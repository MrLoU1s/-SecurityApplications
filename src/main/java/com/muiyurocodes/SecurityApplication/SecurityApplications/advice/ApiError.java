package com.muiyurocodes.SecurityApplication.SecurityApplications.advice;

import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
public class ApiError {

    private LocalDateTime timeStamp;
    private String error;
    private HttpStatus statusCode;//status code include NOT_FOUND, UNAUTHORIZED

    //defines the layout of errors
    public ApiError(){ this.timeStamp = LocalDateTime.now();}

    public ApiError(String error, HttpStatus statusCode){
        this();
        this.error = error;
        this.statusCode = statusCode;

    }
}
