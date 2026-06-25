package com.example.todo.web.mapper;

import com.example.todo.application.dto.request.LoginUserRequest;
import com.example.todo.application.dto.request.RegisterUserRequest;
import com.example.todo.web.request.LoginWebRequest;
import com.example.todo.web.request.SignupWebRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AuthWebMapper {
    RegisterUserRequest toApplication(SignupWebRequest request);

    LoginUserRequest toApplication(LoginWebRequest request);
}
