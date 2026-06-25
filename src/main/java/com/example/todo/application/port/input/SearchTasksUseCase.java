package com.example.todo.application.port.input;

import com.example.todo.application.dto.request.SearchTasksRequest;
import com.example.todo.application.dto.response.PageResponse;
import com.example.todo.application.dto.response.TaskResponse;

public interface SearchTasksUseCase {
    PageResponse<TaskResponse> searchTasks(String userId, SearchTasksRequest request);
}
