package com.example.todo.application.port.input;

import com.example.todo.application.dto.request.CreateTaskRequest;
import com.example.todo.application.dto.response.TaskResponse;

public interface CreateTaskUseCase {
    TaskResponse createTask(String userId, CreateTaskRequest request);
}
