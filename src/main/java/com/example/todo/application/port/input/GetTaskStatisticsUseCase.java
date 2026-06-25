package com.example.todo.application.port.input;

import com.example.todo.application.dto.response.TaskStatisticsResponse;

public interface GetTaskStatisticsUseCase {
    TaskStatisticsResponse getStatistics(String userId);
}
