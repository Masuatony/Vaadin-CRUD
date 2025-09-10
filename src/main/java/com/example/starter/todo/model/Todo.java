package com.example.starter.todo.model;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class Todo {
    private LocalDateTime dateTime;
    private String content;
    private String title;
    private String author;

    private boolean closed = false;
}
