package com.example.todo.application.mapper;

import com.example.todo.application.dto.response.PageResponse;
import com.example.todo.application.dto.response.TaskResponse;
import com.example.todo.domain.model.PageResult;
import com.example.todo.domain.model.Task;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TaskApplicationMapper {
    TaskResponse toResponse(Task task);

    List<TaskResponse> toResponseList(List<Task> tasks);

    default PageResponse<TaskResponse> toPageResponse(PageResult<Task> pageResult) {
        return PageResponse.<TaskResponse>builder()
                .content(toResponseList(pageResult.getContent()))
                .page(pageResult.getPage())
                .size(pageResult.getSize())
                .totalElements(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .last(pageResult.isLast())
                .build();
    }
}
