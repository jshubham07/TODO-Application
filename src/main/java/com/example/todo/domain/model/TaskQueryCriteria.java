package com.example.todo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskQueryCriteria {
    private int page;
    private int size;
    private String sortBy;
    private String sortDirection;
}
