package com.example.todo.infrastructure.persistence.mapper;

import com.example.todo.domain.model.User;
import com.example.todo.infrastructure.persistence.entity.UserJpaEntity;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-25T09:29:14+0530",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class UserPersistenceMapperImpl implements UserPersistenceMapper {

    @Override
    public User toDomain(UserJpaEntity entity) {
        if ( entity == null ) {
            return null;
        }

        User.UserBuilder user = User.builder();

        user.userId( entity.getUserId() );
        user.fullName( entity.getFullName() );
        user.email( entity.getEmail() );
        user.password( entity.getPassword() );
        user.createdAt( entity.getCreatedAt() );
        user.updatedAt( entity.getUpdatedAt() );

        return user.build();
    }

    @Override
    public UserJpaEntity toEntity(User user) {
        if ( user == null ) {
            return null;
        }

        UserJpaEntity.UserJpaEntityBuilder userJpaEntity = UserJpaEntity.builder();

        userJpaEntity.userId( user.getUserId() );
        userJpaEntity.fullName( user.getFullName() );
        userJpaEntity.email( user.getEmail() );
        userJpaEntity.password( user.getPassword() );
        userJpaEntity.createdAt( user.getCreatedAt() );
        userJpaEntity.updatedAt( user.getUpdatedAt() );

        return userJpaEntity.build();
    }
}
