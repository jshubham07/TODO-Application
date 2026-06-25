package com.example.todo.domain.repository;

import com.example.todo.domain.enums.TaskStatus;
import com.example.todo.domain.model.PageResult;
import com.example.todo.domain.model.Task;
import com.example.todo.domain.model.TaskFilterCriteria;
import com.example.todo.domain.model.TaskQueryCriteria;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    Task save(Task task);

    Optional<Task> findById(String taskId);

    Optional<Task> findByIdAndUserId(String taskId, String userId);

    PageResult<Task> findAllByUserId(String userId, TaskQueryCriteria criteria);

    void delete(Task task);

    PageResult<Task> searchTasks(String userId, String keyword, TaskQueryCriteria criteria);

    PageResult<Task> filterTasks(String userId, TaskFilterCriteria criteria);

    List<Task> findOverdueTasks(String userId, LocalDate today);

    long countTasksByStatus(String userId, TaskStatus status);

    long countAllByUserId(String userId);

    long countOverdueTasks(String userId, LocalDate today);

    long countTasksDueToday(String userId, LocalDate today);

    long countUpcomingTasks(String userId, LocalDate today);
}
