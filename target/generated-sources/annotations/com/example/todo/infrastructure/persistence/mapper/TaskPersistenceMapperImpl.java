package com.example.todo.infrastructure.persistence.mapper;

import com.example.todo.domain.model.Task;
import com.example.todo.infrastructure.persistence.entity.TaskJpaEntity;
import com.example.todo.infrastructure.persistence.entity.UserJpaEntity;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-25T09:29:13+0530",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class TaskPersistenceMapperImpl implements TaskPersistenceMapper {

    @Override
    public Task toDomain(TaskJpaEntity entity) {
        if ( entity == null ) {
            return null;
        }

        Task.TaskBuilder task = Task.builder();

        task.userId( entityUserUserId( entity ) );
        task.taskId( entity.getTaskId() );
        task.title( entity.getTitle() );
        task.description( entity.getDescription() );
        task.status( entity.getStatus() );
        task.priority( entity.getPriority() );
        task.dueDate( entity.getDueDate() );
        task.createdAt( entity.getCreatedAt() );
        task.updatedAt( entity.getUpdatedAt() );

        return task.build();
    }

    @Override
    public List<Task> toDomainList(List<TaskJpaEntity> entities) {
        if ( entities == null ) {
            return null;
        }

        List<Task> list = new ArrayList<Task>( entities.size() );
        for ( TaskJpaEntity taskJpaEntity : entities ) {
            list.add( toDomain( taskJpaEntity ) );
        }

        return list;
    }

    @Override
    public TaskJpaEntity toEntity(Task task) {
        if ( task == null ) {
            return null;
        }

        TaskJpaEntity.TaskJpaEntityBuilder taskJpaEntity = TaskJpaEntity.builder();

        taskJpaEntity.taskId( task.getTaskId() );
        taskJpaEntity.title( task.getTitle() );
        taskJpaEntity.description( task.getDescription() );
        taskJpaEntity.status( task.getStatus() );
        taskJpaEntity.priority( task.getPriority() );
        taskJpaEntity.dueDate( task.getDueDate() );
        taskJpaEntity.createdAt( task.getCreatedAt() );
        taskJpaEntity.updatedAt( task.getUpdatedAt() );

        return taskJpaEntity.build();
    }

    private String entityUserUserId(TaskJpaEntity taskJpaEntity) {
        UserJpaEntity user = taskJpaEntity.getUser();
        if ( user == null ) {
            return null;
        }
        return user.getUserId();
    }
}
