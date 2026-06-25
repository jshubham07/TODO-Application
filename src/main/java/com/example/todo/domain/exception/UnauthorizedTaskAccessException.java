package com.example.todo.domain.exception;

public class UnauthorizedTaskAccessException extends DomainException {

    public UnauthorizedTaskAccessException() {
        super("You are not allowed to access this task");
    }
}
