package com.example.todo.web.request;

import com.example.todo.domain.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateTaskStatusWebRequest {
    @NotNull(message = "Status is required")
    private TaskStatus status;
}
