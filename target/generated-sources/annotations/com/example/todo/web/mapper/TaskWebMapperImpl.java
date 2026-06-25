package com.example.todo.web.mapper;

import com.example.todo.application.dto.request.CreateTaskRequest;
import com.example.todo.application.dto.request.UpdateTaskRequest;
import com.example.todo.application.dto.request.UpdateTaskStatusRequest;
import com.example.todo.web.request.CreateTaskWebRequest;
import com.example.todo.web.request.UpdateTaskStatusWebRequest;
import com.example.todo.web.request.UpdateTaskWebRequest;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-06-25T09:29:14+0530",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.10 (Oracle Corporation)"
)
@Component
public class TaskWebMapperImpl implements TaskWebMapper {

    @Override
    public CreateTaskRequest toApplication(CreateTaskWebRequest request) {
        if ( request == null ) {
            return null;
        }

        CreateTaskRequest.CreateTaskRequestBuilder createTaskRequest = CreateTaskRequest.builder();

        createTaskRequest.title( request.getTitle() );
        createTaskRequest.description( request.getDescription() );
        createTaskRequest.status( request.getStatus() );
        createTaskRequest.priority( request.getPriority() );
        createTaskRequest.dueDate( request.getDueDate() );

        return createTaskRequest.build();
    }

    @Override
    public UpdateTaskRequest toApplication(UpdateTaskWebRequest request) {
        if ( request == null ) {
            return null;
        }

        UpdateTaskRequest.UpdateTaskRequestBuilder updateTaskRequest = UpdateTaskRequest.builder();

        updateTaskRequest.title( request.getTitle() );
        updateTaskRequest.description( request.getDescription() );
        updateTaskRequest.status( request.getStatus() );
        updateTaskRequest.priority( request.getPriority() );
        updateTaskRequest.dueDate( request.getDueDate() );

        return updateTaskRequest.build();
    }

    @Override
    public UpdateTaskStatusRequest toApplication(UpdateTaskStatusWebRequest request) {
        if ( request == null ) {
            return null;
        }

        UpdateTaskStatusRequest.UpdateTaskStatusRequestBuilder updateTaskStatusRequest = UpdateTaskStatusRequest.builder();

        updateTaskStatusRequest.status( request.getStatus() );

        return updateTaskStatusRequest.build();
    }
}
