package com.example.todo.application.port.input;

import com.example.todo.application.dto.response.TaskResponse;

public interface GetTaskByIdUseCase {
    TaskResponse getTaskById(String userId, String taskId);
}
