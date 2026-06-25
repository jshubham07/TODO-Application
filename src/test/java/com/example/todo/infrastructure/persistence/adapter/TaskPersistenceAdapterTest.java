package com.example.todo.infrastructure.persistence.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.todo.domain.enums.TaskPriority;
import com.example.todo.domain.enums.TaskStatus;
import com.example.todo.domain.model.PageResult;
import com.example.todo.domain.model.Task;
import com.example.todo.domain.model.TaskFilterCriteria;
import com.example.todo.domain.model.TaskQueryCriteria;
import com.example.todo.infrastructure.persistence.entity.UserJpaEntity;
import com.example.todo.infrastructure.persistence.mapper.TaskPersistenceMapperImpl;
import com.example.todo.infrastructure.persistence.repository.UserJpaRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@Import({TaskPersistenceAdapter.class, TaskPersistenceMapperImpl.class})
class TaskPersistenceAdapterTest {

    @Autowired
    private TaskPersistenceAdapter adapter;

    @Autowired
    private UserJpaRepository userJpaRepository;

    @BeforeEach
    void setUp() {
        userJpaRepository.save(UserJpaEntity.builder()
                .userId("user-1")
                .fullName("Test User")
                .email("test@example.com")
                .password("encoded")
                .build());
    }

    @Test
    void savesAndFindsTaskByOwner() {
        Task saved = adapter.save(Task.builder()
                .taskId("task-1")
                .userId("user-1")
                .title("Repository test")
                .status(TaskStatus.PENDING)
                .priority(TaskPriority.HIGH)
                .dueDate(LocalDate.now().plusDays(2))
                .build());

        assertThat(saved.getTaskId()).isEqualTo("task-1");
        assertThat(adapter.findByIdAndUserId("task-1", "user-1")).isPresent();
        assertThat(adapter.findByIdAndUserId("task-1", "user-2")).isEmpty();
    }

    @Test
    void filtersTasksWithJpaSpecification() {
        adapter.save(Task.builder()
                .taskId("task-2")
                .userId("user-1")
                .title("High priority")
                .status(TaskStatus.IN_PROGRESS)
                .priority(TaskPriority.HIGH)
                .build());

        PageResult<Task> page = adapter.filterTasks("user-1", TaskFilterCriteria.builder()
                .priority(TaskPriority.HIGH)
                .page(0)
                .size(10)
                .build());

        assertThat(page.getContent()).hasSize(1);
        assertThat(page.getContent().get(0).getTitle()).isEqualTo("High priority");
    }

    @Test
    void searchesTasksByTitle() {
        adapter.save(Task.builder()
                .taskId("task-3")
                .userId("user-1")
                .title("Spring Boot interview")
                .status(TaskStatus.PENDING)
                .priority(TaskPriority.MEDIUM)
                .build());

        PageResult<Task> page = adapter.searchTasks("user-1", "interview", TaskQueryCriteria.builder()
                .page(0)
                .size(10)
                .build());

        assertThat(page.getContent()).hasSize(1);
    }
}
