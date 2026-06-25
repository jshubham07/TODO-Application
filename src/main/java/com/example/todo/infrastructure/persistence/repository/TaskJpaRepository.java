package com.example.todo.infrastructure.persistence.repository;

import com.example.todo.domain.enums.TaskStatus;
import com.example.todo.infrastructure.persistence.entity.TaskJpaEntity;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaskJpaRepository extends JpaRepository<TaskJpaEntity, String>, JpaSpecificationExecutor<TaskJpaEntity> {
    Optional<TaskJpaEntity> findByTaskIdAndUser_UserId(String taskId, String userId);

    Page<TaskJpaEntity> findAllByUser_UserId(String userId, Pageable pageable);

    List<TaskJpaEntity> findByUser_UserIdAndStatusNotAndDueDateBefore(String userId, TaskStatus status, LocalDate dueDate);

    long countByUser_UserId(String userId);

    long countByUser_UserIdAndStatus(String userId, TaskStatus status);

    long countByUser_UserIdAndStatusNotAndDueDateBefore(String userId, TaskStatus status, LocalDate dueDate);

    long countByUser_UserIdAndDueDate(String userId, LocalDate dueDate);

    long countByUser_UserIdAndStatusNotAndDueDateAfter(String userId, TaskStatus status, LocalDate dueDate);
}
