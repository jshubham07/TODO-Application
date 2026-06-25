package com.example.todo.infrastructure.persistence.adapter;

import com.example.todo.application.port.output.TaskRepositoryPort;
import com.example.todo.domain.enums.TaskStatus;
import com.example.todo.domain.exception.UserNotFoundException;
import com.example.todo.domain.model.PageResult;
import com.example.todo.domain.model.Task;
import com.example.todo.domain.model.TaskFilterCriteria;
import com.example.todo.domain.model.TaskQueryCriteria;
import com.example.todo.infrastructure.persistence.entity.TaskJpaEntity;
import com.example.todo.infrastructure.persistence.entity.UserJpaEntity;
import com.example.todo.infrastructure.persistence.mapper.TaskPersistenceMapper;
import com.example.todo.infrastructure.persistence.repository.TaskJpaRepository;
import com.example.todo.infrastructure.persistence.repository.UserJpaRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class TaskPersistenceAdapter implements TaskRepositoryPort {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final Map<String, String> SORT_FIELDS = Map.of(
            "title", "title",
            "status", "status",
            "priority", "priority",
            "dueDate", "dueDate",
            "createdAt", "createdAt",
            "updatedAt", "updatedAt"
    );

    private final TaskJpaRepository taskJpaRepository;
    private final UserJpaRepository userJpaRepository;
    private final TaskPersistenceMapper taskMapper;

    @Override
    public Task save(Task task) {
        UserJpaEntity user = userJpaRepository.findById(task.getUserId())
                .orElseThrow(() -> new UserNotFoundException(task.getUserId()));
        TaskJpaEntity entity = taskMapper.toEntity(task);
        entity.setUser(user);
        return taskMapper.toDomain(taskJpaRepository.save(entity));
    }

    @Override
    public Optional<Task> findById(String taskId) {
        return taskJpaRepository.findById(taskId).map(taskMapper::toDomain);
    }

    @Override
    public Optional<Task> findByIdAndUserId(String taskId, String userId) {
        return taskJpaRepository.findByTaskIdAndUser_UserId(taskId, userId).map(taskMapper::toDomain);
    }

    @Override
    public PageResult<Task> findAllByUserId(String userId, TaskQueryCriteria criteria) {
        Page<TaskJpaEntity> page = taskJpaRepository.findAllByUser_UserId(userId, toPageable(criteria));
        return toPageResult(page);
    }

    @Override
    public void delete(Task task) {
        taskJpaRepository.deleteById(task.getTaskId());
    }

    @Override
    public PageResult<Task> searchTasks(String userId, String keyword, TaskQueryCriteria criteria) {
        Page<TaskJpaEntity> page = taskJpaRepository.findAll(searchSpecification(userId, keyword), toPageable(criteria));
        return toPageResult(page);
    }

    @Override
    public PageResult<Task> filterTasks(String userId, TaskFilterCriteria criteria) {
        Page<TaskJpaEntity> page = taskJpaRepository.findAll(filterSpecification(userId, criteria), toPageable(criteria));
        return toPageResult(page);
    }

    @Override
    public List<Task> findOverdueTasks(String userId, LocalDate today) {
        return taskMapper.toDomainList(taskJpaRepository.findByUser_UserIdAndStatusNotAndDueDateBefore(
                userId, TaskStatus.COMPLETED, today));
    }

    @Override
    public long countTasksByStatus(String userId, TaskStatus status) {
        return taskJpaRepository.countByUser_UserIdAndStatus(userId, status);
    }

    @Override
    public long countAllByUserId(String userId) {
        return taskJpaRepository.countByUser_UserId(userId);
    }

    @Override
    public long countOverdueTasks(String userId, LocalDate today) {
        return taskJpaRepository.countByUser_UserIdAndStatusNotAndDueDateBefore(userId, TaskStatus.COMPLETED, today);
    }

    @Override
    public long countTasksDueToday(String userId, LocalDate today) {
        return taskJpaRepository.countByUser_UserIdAndDueDate(userId, today);
    }

    @Override
    public long countUpcomingTasks(String userId, LocalDate today) {
        return taskJpaRepository.countByUser_UserIdAndStatusNotAndDueDateAfter(userId, TaskStatus.COMPLETED, today);
    }

    private PageResult<Task> toPageResult(Page<TaskJpaEntity> page) {
        return PageResult.<Task>builder()
                .content(taskMapper.toDomainList(page.getContent()))
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    private Pageable toPageable(TaskQueryCriteria criteria) {
        int page = criteria == null ? 0 : Math.max(criteria.getPage(), 0);
        int size = criteria == null || criteria.getSize() <= 0 ? DEFAULT_PAGE_SIZE : Math.min(criteria.getSize(), MAX_PAGE_SIZE);
        String requestedSort = criteria == null ? null : criteria.getSortBy();
        String sortBy = requestedSort == null ? "createdAt" : SORT_FIELDS.getOrDefault(requestedSort, "createdAt");
        Sort.Direction direction = "asc".equalsIgnoreCase(criteria == null ? null : criteria.getSortDirection())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        return PageRequest.of(page, size, Sort.by(direction, sortBy));
    }

    private Pageable toPageable(TaskFilterCriteria criteria) {
        return toPageable(TaskQueryCriteria.builder()
                .page(criteria == null ? 0 : criteria.getPage())
                .size(criteria == null ? DEFAULT_PAGE_SIZE : criteria.getSize())
                .sortBy(criteria == null ? null : criteria.getSortBy())
                .sortDirection(criteria == null ? null : criteria.getSortDirection())
                .build());
    }

    private Specification<TaskJpaEntity> searchSpecification(String userId, String keyword) {
        return (root, query, cb) -> {
            String pattern = "%" + keyword.toLowerCase() + "%";
            return cb.and(
                    cb.equal(root.get("user").get("userId"), userId),
                    cb.or(
                            cb.like(cb.lower(root.get("title")), pattern),
                            cb.like(cb.lower(root.get("description")), pattern)
                    )
            );
        };
    }

    private Specification<TaskJpaEntity> filterSpecification(String userId, TaskFilterCriteria criteria) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("user").get("userId"), userId));
            if (criteria != null && criteria.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), criteria.getStatus()));
            }
            if (criteria != null && criteria.getPriority() != null) {
                predicates.add(cb.equal(root.get("priority"), criteria.getPriority()));
            }
            if (criteria != null && criteria.getDueDate() != null) {
                predicates.add(cb.equal(root.get("dueDate"), criteria.getDueDate()));
            }
            if (criteria != null && Boolean.TRUE.equals(criteria.getOverdue())) {
                predicates.add(cb.lessThan(root.get("dueDate"), LocalDate.now()));
                predicates.add(cb.notEqual(root.get("status"), TaskStatus.COMPLETED));
            }
            if (criteria != null && Boolean.TRUE.equals(criteria.getUpcoming())) {
                predicates.add(cb.greaterThan(root.get("dueDate"), LocalDate.now()));
                predicates.add(cb.notEqual(root.get("status"), TaskStatus.COMPLETED));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
