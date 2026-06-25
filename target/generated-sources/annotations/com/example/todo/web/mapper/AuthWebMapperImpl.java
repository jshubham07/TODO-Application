package com.example.todo.web.mapper;

import com.example.todo.application.dto.request.LoginUserRequest;
import com.example.todo.application.dto.request.RegisterUserRequest;
import com.example.todo.web.request.LoginWebRequest;
import com.example.todo.web.request.SignupWebRequest;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-25T09:29:14+0530",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class AuthWebMapperImpl implements AuthWebMapper {

    @Override
    public RegisterUserRequest toApplication(SignupWebRequest request) {
        if ( request == null ) {
            return null;
        }

        RegisterUserRequest.RegisterUserRequestBuilder registerUserRequest = RegisterUserRequest.builder();

        registerUserRequest.fullName( request.getFullName() );
        registerUserRequest.email( request.getEmail() );
        registerUserRequest.password( request.getPassword() );
        registerUserRequest.confirmPassword( request.getConfirmPassword() );

        return registerUserRequest.build();
    }

    @Override
    public LoginUserRequest toApplication(LoginWebRequest request) {
        if ( request == null ) {
            return null;
        }

        LoginUserRequest.LoginUserRequestBuilder loginUserRequest = LoginUserRequest.builder();

        loginUserRequest.email( request.getEmail() );
        loginUserRequest.password( request.getPassword() );

        return loginUserRequest.build();
    }
}
