package com.example.todo.application.port.input;

import com.example.todo.application.dto.request.UpdateTaskRequest;
import com.example.todo.application.dto.response.TaskResponse;

public interface UpdateTaskUseCase {
    TaskResponse updateTask(String userId, String taskId, UpdateTaskRequest request);
}
