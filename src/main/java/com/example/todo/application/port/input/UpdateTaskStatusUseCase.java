package com.example.todo.application.port.input;

import com.example.todo.application.dto.request.UpdateTaskStatusRequest;
import com.example.todo.application.dto.response.TaskResponse;

public interface UpdateTaskStatusUseCase {
    TaskResponse updateStatus(String userId, String taskId, UpdateTaskStatusRequest request);
}
