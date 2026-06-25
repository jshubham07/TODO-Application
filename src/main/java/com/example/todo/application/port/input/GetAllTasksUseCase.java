package com.example.todo.application.port.input;

import com.example.todo.application.dto.request.TaskQueryRequest;
import com.example.todo.application.dto.response.PageResponse;
import com.example.todo.application.dto.response.TaskResponse;

public interface GetAllTasksUseCase {
    PageResponse<TaskResponse> getAllTasks(String userId, TaskQueryRequest request);
}
