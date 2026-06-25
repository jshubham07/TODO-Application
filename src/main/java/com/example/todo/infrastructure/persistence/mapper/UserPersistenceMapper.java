package com.example.todo.infrastructure.persistence.mapper;

import com.example.todo.domain.model.User;
import com.example.todo.infrastructure.persistence.entity.UserJpaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserPersistenceMapper {
    User toDomain(UserJpaEntity entity);

    @Mapping(target = "tasks", ignore = true)
    UserJpaEntity toEntity(User user);
}
