package com.schoolportal.User.Exception;

public class InValidTokenException extends RuntimeException {
    public InValidTokenException(String message) {
        super(message);
    }
}
