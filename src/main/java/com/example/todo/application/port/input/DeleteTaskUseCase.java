package com.example.todo.application.port.input;

public interface DeleteTaskUseCase {
    void deleteTask(String userId, String taskId);
}
