package com.example.todo.domain.exception;

public class InvalidTokenException extends DomainException {

    public InvalidTokenException(String message) {
        super(message);
    }
}
