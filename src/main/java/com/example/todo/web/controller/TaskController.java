package com.example.todo.web.controller;

import com.example.todo.application.dto.request.FilterTasksRequest;
import com.example.todo.application.dto.request.SearchTasksRequest;
import com.example.todo.application.dto.request.TaskQueryRequest;
import com.example.todo.application.dto.response.PageResponse;
import com.example.todo.application.dto.response.TaskResponse;
import com.example.todo.application.dto.response.TaskStatisticsResponse;
import com.example.todo.application.port.input.CreateTaskUseCase;
import com.example.todo.application.port.input.DeleteTaskUseCase;
import com.example.todo.application.port.input.FilterTasksUseCase;
import com.example.todo.application.port.input.GetAllTasksUseCase;
import com.example.todo.application.port.input.GetTaskByIdUseCase;
import com.example.todo.application.port.input.GetTaskStatisticsUseCase;
import com.example.todo.application.port.input.SearchTasksUseCase;
import com.example.todo.application.port.input.UpdateTaskStatusUseCase;
import com.example.todo.application.port.input.UpdateTaskUseCase;
import com.example.todo.domain.enums.TaskPriority;
import com.example.todo.domain.enums.TaskStatus;
import com.example.todo.infrastructure.security.AuthenticatedUser;
import com.example.todo.web.mapper.TaskWebMapper;
import com.example.todo.web.request.CreateTaskWebRequest;
import com.example.todo.web.request.UpdateTaskStatusWebRequest;
import com.example.todo.web.request.UpdateTaskWebRequest;
import com.example.todo.web.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "JWT-protected task management APIs")
public class TaskController {

    private final CreateTaskUseCase createTaskUseCase;
    private final GetTaskByIdUseCase getTaskByIdUseCase;
    private final GetAllTasksUseCase getAllTasksUseCase;
    private final UpdateTaskUseCase updateTaskUseCase;
    private final DeleteTaskUseCase deleteTaskUseCase;
    private final UpdateTaskStatusUseCase updateTaskStatusUseCase;
    private final SearchTasksUseCase searchTasksUseCase;
    private final FilterTasksUseCase filterTasksUseCase;
    private final GetTaskStatisticsUseCase getTaskStatisticsUseCase;
    private final TaskWebMapper taskWebMapper;

    @PostMapping
    @Operation(summary = "Create a task for the authenticated user")
    public ResponseEntity<ApiResponse<TaskResponse>> createTask(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody CreateTaskWebRequest request
    ) {
        TaskResponse response = createTaskUseCase.createTask(user.getUserId(), taskWebMapper.toApplication(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Task created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get paginated tasks for the authenticated user")
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> getAllTasks(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection
    ) {
        TaskQueryRequest request = TaskQueryRequest.builder()
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();
        return ResponseEntity.ok(ApiResponse.success("Tasks retrieved successfully", getAllTasksUseCase.getAllTasks(user.getUserId(), request)));
    }

    @GetMapping("/{taskId}")
    @Operation(summary = "Get one task by id")
    public ResponseEntity<ApiResponse<TaskResponse>> getTask(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable String taskId
    ) {
        return ResponseEntity.ok(ApiResponse.success("Task retrieved successfully", getTaskByIdUseCase.getTaskById(user.getUserId(), taskId)));
    }

    @PutMapping("/{taskId}")
    @Operation(summary = "Update a task")
    public ResponseEntity<ApiResponse<TaskResponse>> updateTask(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable String taskId,
            @Valid @RequestBody UpdateTaskWebRequest request
    ) {
        TaskResponse response = updateTaskUseCase.updateTask(user.getUserId(), taskId, taskWebMapper.toApplication(request));
        return ResponseEntity.ok(ApiResponse.success("Task updated successfully", response));
    }

    @DeleteMapping("/{taskId}")
    @Operation(summary = "Delete a task")
    public ResponseEntity<ApiResponse<Void>> deleteTask(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable String taskId
    ) {
        deleteTaskUseCase.deleteTask(user.getUserId(), taskId);
        return ResponseEntity.ok(ApiResponse.success("Task deleted successfully", null));
    }

    @PatchMapping("/{taskId}/status")
    @Operation(summary = "Update task status")
    public ResponseEntity<ApiResponse<TaskResponse>> updateStatus(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable String taskId,
            @Valid @RequestBody UpdateTaskStatusWebRequest request
    ) {
        TaskResponse response = updateTaskStatusUseCase.updateStatus(user.getUserId(), taskId, taskWebMapper.toApplication(request));
        return ResponseEntity.ok(ApiResponse.success("Task status updated successfully", response));
    }

    @GetMapping("/search")
    @Operation(summary = "Search tasks by title or description")
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> searchTasks(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection
    ) {
        SearchTasksRequest request = SearchTasksRequest.builder()
                .keyword(keyword)
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();
        return ResponseEntity.ok(ApiResponse.success("Tasks search completed successfully", searchTasksUseCase.searchTasks(user.getUserId(), request)));
    }

    @GetMapping("/filter")
    @Operation(summary = "Filter tasks by status, priority, due date, overdue, or upcoming")
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> filterTasks(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate,
            @RequestParam(required = false) Boolean overdue,
            @RequestParam(required = false) Boolean upcoming,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection
    ) {
        FilterTasksRequest request = FilterTasksRequest.builder()
                .status(status)
                .priority(priority)
                .dueDate(dueDate)
                .overdue(overdue)
                .upcoming(upcoming)
                .page(page)
                .size(size)
                .sortBy(sortBy)
                .sortDirection(sortDirection)
                .build();
        return ResponseEntity.ok(ApiResponse.success("Tasks filtered successfully", filterTasksUseCase.filterTasks(user.getUserId(), request)));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get dashboard statistics")
    public ResponseEntity<ApiResponse<TaskStatisticsResponse>> getStatistics(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(ApiResponse.success("Statistics retrieved successfully", getTaskStatisticsUseCase.getStatistics(user.getUserId())));
    }
}
