package com.example.todo.application.usecase;

import com.example.todo.application.dto.request.CreateTaskRequest;
import com.example.todo.application.dto.request.FilterTasksRequest;
import com.example.todo.application.dto.request.SearchTasksRequest;
import com.example.todo.application.dto.request.TaskQueryRequest;
import com.example.todo.application.dto.request.UpdateTaskRequest;
import com.example.todo.application.dto.request.UpdateTaskStatusRequest;
import com.example.todo.application.dto.response.PageResponse;
import com.example.todo.application.dto.response.TaskResponse;
import com.example.todo.application.dto.response.TaskStatisticsResponse;
import com.example.todo.application.mapper.TaskApplicationMapper;
import com.example.todo.application.port.input.CreateTaskUseCase;
import com.example.todo.application.port.input.DeleteTaskUseCase;
import com.example.todo.application.port.input.FilterTasksUseCase;
import com.example.todo.application.port.input.GetAllTasksUseCase;
import com.example.todo.application.port.input.GetTaskByIdUseCase;
import com.example.todo.application.port.input.GetTaskStatisticsUseCase;
import com.example.todo.application.port.input.SearchTasksUseCase;
import com.example.todo.application.port.input.UpdateTaskStatusUseCase;
import com.example.todo.application.port.input.UpdateTaskUseCase;
import com.example.todo.application.port.output.TaskRepositoryPort;
import com.example.todo.domain.enums.TaskPriority;
import com.example.todo.domain.enums.TaskStatus;
import com.example.todo.domain.exception.TaskNotFoundException;
import com.example.todo.domain.exception.UnauthorizedTaskAccessException;
import com.example.todo.domain.exception.ValidationException;
import com.example.todo.domain.model.Task;
import com.example.todo.domain.model.TaskFilterCriteria;
import com.example.todo.domain.model.TaskQueryCriteria;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskUseCaseService implements CreateTaskUseCase, GetTaskByIdUseCase, GetAllTasksUseCase,
        UpdateTaskUseCase, DeleteTaskUseCase, UpdateTaskStatusUseCase, SearchTasksUseCase,
        FilterTasksUseCase, GetTaskStatisticsUseCase {

    private static final int TITLE_MAX_LENGTH = 150;
    private static final int DESCRIPTION_MAX_LENGTH = 1000;

    private final TaskRepositoryPort taskRepository;
    private final TaskApplicationMapper taskMapper;

    @Override
    @Transactional
    public TaskResponse createTask(String userId, CreateTaskRequest request) {
        requireUserId(userId);
        validateTaskPayload(request.getTitle(), request.getDescription());
        Task task = Task.builder()
                .taskId(UUID.randomUUID().toString())
                .title(request.getTitle().trim())
                .description(cleanOptionalText(request.getDescription()))
                .status(request.getStatus() == null ? TaskStatus.PENDING : request.getStatus())
                .priority(request.getPriority() == null ? TaskPriority.MEDIUM : request.getPriority())
                .dueDate(request.getDueDate())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .userId(userId)
                .build();
        Task savedTask = taskRepository.save(task);
        log.info("Created task {} for user {}", savedTask.getTaskId(), userId);
        return taskMapper.toResponse(savedTask);
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTaskById(String userId, String taskId) {
        return taskMapper.toResponse(getOwnedTask(userId, taskId));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> getAllTasks(String userId, TaskQueryRequest request) {
        requireUserId(userId);
        return taskMapper.toPageResponse(taskRepository.findAllByUserId(userId, toCriteria(request)));
    }

    @Override
    @Transactional
    public TaskResponse updateTask(String userId, String taskId, UpdateTaskRequest request) {
        validateTaskPayload(request.getTitle(), request.getDescription());
        Task task = getOwnedTask(userId, taskId);
        task.setTitle(request.getTitle().trim());
        task.setDescription(cleanOptionalText(request.getDescription()));
        task.setStatus(request.getStatus() == null ? task.getStatus() : request.getStatus());
        task.setPriority(request.getPriority() == null ? task.getPriority() : request.getPriority());
        task.setDueDate(request.getDueDate());
        task.setUpdatedAt(LocalDateTime.now());
        Task savedTask = taskRepository.save(task);
        log.info("Updated task {} for user {}", taskId, userId);
        return taskMapper.toResponse(savedTask);
    }

    @Override
    @Transactional
    public void deleteTask(String userId, String taskId) {
        Task task = getOwnedTask(userId, taskId);
        taskRepository.delete(task);
        log.info("Deleted task {} for user {}", taskId, userId);
    }

    @Override
    @Transactional
    public TaskResponse updateStatus(String userId, String taskId, UpdateTaskStatusRequest request) {
        if (request == null || request.getStatus() == null) {
            throw new ValidationException("Status is required");
        }
        Task task = getOwnedTask(userId, taskId);
        task.setStatus(request.getStatus());
        task.setUpdatedAt(LocalDateTime.now());
        Task savedTask = taskRepository.save(task);
        log.info("Changed status of task {} to {}", taskId, request.getStatus());
        return taskMapper.toResponse(savedTask);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> searchTasks(String userId, SearchTasksRequest request) {
        requireUserId(userId);
        if (request == null || isBlank(request.getKeyword())) {
            return getAllTasks(userId, TaskQueryRequest.builder()
                    .page(request == null ? 0 : request.getPage())
                    .size(request == null ? 10 : request.getSize())
                    .sortBy(request == null ? "createdAt" : request.getSortBy())
                    .sortDirection(request == null ? "desc" : request.getSortDirection())
                    .build());
        }
        TaskQueryCriteria criteria = TaskQueryCriteria.builder()
                .page(request.getPage())
                .size(request.getSize())
                .sortBy(request.getSortBy())
                .sortDirection(request.getSortDirection())
                .build();
        return taskMapper.toPageResponse(taskRepository.searchTasks(userId, request.getKeyword().trim(), criteria));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> filterTasks(String userId, FilterTasksRequest request) {
        requireUserId(userId);
        FilterTasksRequest safeRequest = request == null ? FilterTasksRequest.builder().build() : request;
        TaskFilterCriteria criteria = TaskFilterCriteria.builder()
                .status(safeRequest.getStatus())
                .priority(safeRequest.getPriority())
                .dueDate(safeRequest.getDueDate())
                .overdue(safeRequest.getOverdue())
                .upcoming(safeRequest.getUpcoming())
                .page(safeRequest.getPage())
                .size(safeRequest.getSize())
                .sortBy(safeRequest.getSortBy())
                .sortDirection(safeRequest.getSortDirection())
                .build();
        return taskMapper.toPageResponse(taskRepository.filterTasks(userId, criteria));
    }

    @Override
    @Transactional(readOnly = true)
    public TaskStatisticsResponse getStatistics(String userId) {
        requireUserId(userId);
        LocalDate today = LocalDate.now();
        long total = taskRepository.countAllByUserId(userId);
        long completed = taskRepository.countTasksByStatus(userId, TaskStatus.COMPLETED);
        double completionPercentage = total == 0 ? 0.0 : (completed * 100.0) / total;

        return TaskStatisticsResponse.builder()
                .totalTasks(total)
                .pendingTasks(taskRepository.countTasksByStatus(userId, TaskStatus.PENDING))
                .inProgressTasks(taskRepository.countTasksByStatus(userId, TaskStatus.IN_PROGRESS))
                .completedTasks(completed)
                .overdueTasks(taskRepository.countOverdueTasks(userId, today))
                .tasksDueToday(taskRepository.countTasksDueToday(userId, today))
                .upcomingTasks(taskRepository.countUpcomingTasks(userId, today))
                .completionPercentage(Math.round(completionPercentage * 10.0) / 10.0)
                .build();
    }

    private Task getOwnedTask(String userId, String taskId) {
        requireUserId(userId);
        if (isBlank(taskId)) {
            throw new ValidationException("Task id is required");
        }
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException(taskId));
        if (!userId.equals(task.getUserId())) {
            throw new UnauthorizedTaskAccessException();
        }
        return task;
    }

    private TaskQueryCriteria toCriteria(TaskQueryRequest request) {
        TaskQueryRequest safeRequest = request == null ? TaskQueryRequest.builder().build() : request;
        return TaskQueryCriteria.builder()
                .page(safeRequest.getPage())
                .size(safeRequest.getSize())
                .sortBy(safeRequest.getSortBy())
                .sortDirection(safeRequest.getSortDirection())
                .build();
    }

    private void validateTaskPayload(String title, String description) {
        if (isBlank(title)) {
            throw new ValidationException("Task title cannot be blank");
        }
        if (title.trim().length() > TITLE_MAX_LENGTH) {
            throw new ValidationException("Task title must be at most " + TITLE_MAX_LENGTH + " characters");
        }
        if (description != null && description.length() > DESCRIPTION_MAX_LENGTH) {
            throw new ValidationException("Description must be at most " + DESCRIPTION_MAX_LENGTH + " characters");
        }
    }

    private void requireUserId(String userId) {
        if (isBlank(userId)) {
            throw new ValidationException("Authenticated user id is required");
        }
    }

    private String cleanOptionalText(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
