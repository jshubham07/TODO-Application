package com.example.todo.infrastructure.persistence.mapper;

import com.example.todo.domain.model.Task;
import com.example.todo.infrastructure.persistence.entity.TaskJpaEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TaskPersistenceMapper {

    @Mapping(source = "user.userId", target = "userId")
    Task toDomain(TaskJpaEntity entity);

    List<Task> toDomainList(List<TaskJpaEntity> entities);

    @Mapping(target = "user", ignore = true)
    TaskJpaEntity toEntity(Task task);
}
