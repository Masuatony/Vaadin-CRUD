package com.example.starter.todo.model;

import lombok.Builder;
import lombok.Data;
import nonapi.io.github.classgraph.json.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@Document
public class Todo {
    @Id
    private String id;

    private LocalDateTime dateTime;
    private String content;
    private String title;
    private String author;

    private boolean closed = false;
}
