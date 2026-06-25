package com.example.todo.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.todo.application.dto.request.CreateTaskRequest;
import com.example.todo.application.dto.request.TaskQueryRequest;
import com.example.todo.application.dto.request.UpdateTaskStatusRequest;
import com.example.todo.application.dto.response.PageResponse;
import com.example.todo.application.dto.response.TaskResponse;
import com.example.todo.application.mapper.TaskApplicationMapper;
import com.example.todo.application.port.output.TaskRepositoryPort;
import com.example.todo.domain.enums.TaskPriority;
import com.example.todo.domain.enums.TaskStatus;
import com.example.todo.domain.exception.UnauthorizedTaskAccessException;
import com.example.todo.domain.model.PageResult;
import com.example.todo.domain.model.Task;
import com.example.todo.domain.model.TaskFilterCriteria;
import com.example.todo.domain.model.TaskQueryCriteria;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class TaskUseCaseServiceTest {

    private InMemoryTaskRepository repository;
    private TaskUseCaseService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTaskRepository();
        TaskApplicationMapper mapper = Mappers.getMapper(TaskApplicationMapper.class);
        service = new TaskUseCaseService(repository, mapper);
    }

    @Test
    void createsTaskForAuthenticatedUser() {
        TaskResponse response = service.createTask("user-1", CreateTaskRequest.builder()
                .title("Write tests")
                .description("Cover use cases")
                .priority(TaskPriority.HIGH)
                .status(TaskStatus.PENDING)
                .dueDate(LocalDate.now().plusDays(1))
                .build());

        assertThat(response.getTaskId()).isNotBlank();
        assertThat(response.getTitle()).isEqualTo("Write tests");
        assertThat(repository.tasks).hasSize(1);
    }

    @Test
    void rejectsBlankTitle() {
        assertThatThrownBy(() -> service.createTask("user-1", CreateTaskRequest.builder().title(" ").build()))
                .isInstanceOf(com.example.todo.domain.exception.ValidationException.class)
                .hasMessageContaining("Task title");
    }

    @Test
    void doesNotReturnAnotherUsersTask() {
        TaskResponse response = service.createTask("user-1", CreateTaskRequest.builder().title("Private").build());

        assertThatThrownBy(() -> service.getTaskById("user-2", response.getTaskId()))
                .isInstanceOf(UnauthorizedTaskAccessException.class);
    }

    @Test
    void updatesStatusAndStatistics() {
        TaskResponse response = service.createTask("user-1", CreateTaskRequest.builder().title("Finish").build());
        service.updateStatus("user-1", response.getTaskId(), UpdateTaskStatusRequest.builder()
                .status(TaskStatus.COMPLETED)
                .build());

        assertThat(service.getStatistics("user-1").getCompletedTasks()).isEqualTo(1);
        assertThat(service.getStatistics("user-1").getCompletionPercentage()).isEqualTo(100.0);
    }

    @Test
    void returnsPaginatedTasks() {
        service.createTask("user-1", CreateTaskRequest.builder().title("A").build());
        service.createTask("user-1", CreateTaskRequest.builder().title("B").build());

        PageResponse<TaskResponse> page = service.getAllTasks("user-1", TaskQueryRequest.builder()
                .page(0)
                .size(10)
                .build());

        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getTotalElements()).isEqualTo(2);
    }

    private static class InMemoryTaskRepository implements TaskRepositoryPort {
        private final Map<String, Task> tasks = new LinkedHashMap<>();

        @Override
        public Task save(Task task) {
            tasks.put(task.getTaskId(), task);
            return task;
        }

        @Override
        public Optional<Task> findById(String taskId) {
            return Optional.ofNullable(tasks.get(taskId));
        }

        @Override
        public Optional<Task> findByIdAndUserId(String taskId, String userId) {
            Task task = tasks.get(taskId);
            return task != null && task.getUserId().equals(userId) ? Optional.of(task) : Optional.empty();
        }

        @Override
        public PageResult<Task> findAllByUserId(String userId, TaskQueryCriteria criteria) {
            List<Task> filtered = tasks.values().stream()
                    .filter(task -> task.getUserId().equals(userId))
                    .sorted(Comparator.comparing(Task::getTitle))
                    .toList();
            return page(filtered, criteria.getPage(), criteria.getSize());
        }

        @Override
        public void delete(Task task) {
            tasks.remove(task.getTaskId());
        }

        @Override
        public PageResult<Task> searchTasks(String userId, String keyword, TaskQueryCriteria criteria) {
            List<Task> filtered = tasks.values().stream()
                    .filter(task -> task.getUserId().equals(userId))
                    .filter(task -> task.getTitle().toLowerCase().contains(keyword.toLowerCase()))
                    .toList();
            return page(filtered, criteria.getPage(), criteria.getSize());
        }

        @Override
        public PageResult<Task> filterTasks(String userId, TaskFilterCriteria criteria) {
            List<Task> filtered = new ArrayList<>(tasks.values()).stream()
                    .filter(task -> task.getUserId().equals(userId))
                    .filter(task -> criteria.getStatus() == null || task.getStatus() == criteria.getStatus())
                    .filter(task -> criteria.getPriority() == null || task.getPriority() == criteria.getPriority())
                    .toList();
            return page(filtered, criteria.getPage(), criteria.getSize());
        }

        @Override
        public List<Task> findOverdueTasks(String userId, LocalDate today) {
            return tasks.values().stream()
                    .filter(task -> task.getUserId().equals(userId))
                    .filter(task -> task.getDueDate() != null && task.getDueDate().isBefore(today))
                    .toList();
        }

        @Override
        public long countTasksByStatus(String userId, TaskStatus status) {
            return tasks.values().stream()
                    .filter(task -> task.getUserId().equals(userId))
                    .filter(task -> task.getStatus() == status)
                    .count();
        }

        @Override
        public long countAllByUserId(String userId) {
            return tasks.values().stream().filter(task -> task.getUserId().equals(userId)).count();
        }

        @Override
        public long countOverdueTasks(String userId, LocalDate today) {
            return findOverdueTasks(userId, today).stream()
                    .filter(task -> task.getStatus() != TaskStatus.COMPLETED)
                    .count();
        }

        @Override
        public long countTasksDueToday(String userId, LocalDate today) {
            return tasks.values().stream()
                    .filter(task -> task.getUserId().equals(userId))
                    .filter(task -> today.equals(task.getDueDate()))
                    .count();
        }

        @Override
        public long countUpcomingTasks(String userId, LocalDate today) {
            return tasks.values().stream()
                    .filter(task -> task.getUserId().equals(userId))
                    .filter(task -> task.getDueDate() != null && task.getDueDate().isAfter(today))
                    .filter(task -> task.getStatus() != TaskStatus.COMPLETED)
                    .count();
        }

        private PageResult<Task> page(List<Task> all, int page, int size) {
            int safeSize = size <= 0 ? 10 : size;
            int from = Math.min(Math.max(page, 0) * safeSize, all.size());
            int to = Math.min(from + safeSize, all.size());
            return PageResult.<Task>builder()
                    .content(all.subList(from, to))
                    .page(Math.max(page, 0))
                    .size(safeSize)
                    .totalElements(all.size())
                    .totalPages((int) Math.ceil(all.size() / (double) safeSize))
                    .last(to >= all.size())
                    .build();
        }
    }
}
