package com.schoolportal.User.Exception;

public class EmailAlreadyExistsException  extends RuntimeException{
    public EmailAlreadyExistsException(String message)
    {
        super(message);
    }
}
