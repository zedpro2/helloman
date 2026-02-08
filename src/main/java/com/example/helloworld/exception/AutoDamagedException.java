package com.example.helloworld.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Error 406
@ResponseStatus(value = HttpStatus.NOT_ACCEPTABLE)
public class AutoDamagedException extends RuntimeException {
    public AutoDamagedException(String message) {
        super(message);
    }
}