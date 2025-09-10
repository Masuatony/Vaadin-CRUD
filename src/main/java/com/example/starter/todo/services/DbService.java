package com.example.starter.todo.services;

import com.example.starter.todo.model.Todo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

public interface DbService {
    List<Todo> getAllItems();

    void deleteTodos(Set<Todo> todos);

    void addTodos(Todo todo);
}
