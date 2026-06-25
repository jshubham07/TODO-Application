package com.example.todo.application.mapper;

import com.example.todo.application.dto.response.UserResponse;
import com.example.todo.domain.model.User;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-25T09:29:14+0530",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class UserApplicationMapperImpl implements UserApplicationMapper {

    @Override
    public UserResponse toResponse(User user) {
        if ( user == null ) {
            return null;
        }

        UserResponse.UserResponseBuilder userResponse = UserResponse.builder();

        userResponse.userId( user.getUserId() );
        userResponse.fullName( user.getFullName() );
        userResponse.email( user.getEmail() );

        return userResponse.build();
    }
}
