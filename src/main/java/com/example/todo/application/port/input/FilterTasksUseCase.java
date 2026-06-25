package com.example.todo.application.port.input;

import com.example.todo.application.dto.request.FilterTasksRequest;
import com.example.todo.application.dto.response.PageResponse;
import com.example.todo.application.dto.response.TaskResponse;

public interface FilterTasksUseCase {
    PageResponse<TaskResponse> filterTasks(String userId, FilterTasksRequest request);
}
