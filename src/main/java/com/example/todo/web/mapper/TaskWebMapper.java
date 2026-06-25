package com.example.todo.web.mapper;

import com.example.todo.application.dto.request.CreateTaskRequest;
import com.example.todo.application.dto.request.UpdateTaskRequest;
import com.example.todo.application.dto.request.UpdateTaskStatusRequest;
import com.example.todo.web.request.CreateTaskWebRequest;
import com.example.todo.web.request.UpdateTaskStatusWebRequest;
import com.example.todo.web.request.UpdateTaskWebRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TaskWebMapper {
    CreateTaskRequest toApplication(CreateTaskWebRequest request);

    UpdateTaskRequest toApplication(UpdateTaskWebRequest request);

    UpdateTaskStatusRequest toApplication(UpdateTaskStatusWebRequest request);
}
