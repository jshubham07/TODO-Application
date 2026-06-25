package com.example.todo.domain.exception;

public class TaskNotFoundException extends DomainException {

    public TaskNotFoundException(String taskId) {
        super("Task not found: " + taskId);
    }
}
