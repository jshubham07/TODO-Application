package com.example.todo.application.mapper;

import com.example.todo.application.dto.response.UserResponse;
import com.example.todo.domain.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserApplicationMapper {
    UserResponse toResponse(User user);
}
