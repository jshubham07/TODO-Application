package com.example.todo.application.dto.request;

import com.example.todo.domain.enums.TaskPriority;
import com.example.todo.domain.enums.TaskStatus;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FilterTasksRequest {
    private TaskStatus status;
    private TaskPriority priority;
    private LocalDate dueDate;
    private Boolean overdue;
    private Boolean upcoming;
    private int page;
    private int size;
    private String sortBy;
    private String sortDirection;
}
