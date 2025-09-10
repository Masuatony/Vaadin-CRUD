package com.example.starter.todo.repo;

import com.example.starter.todo.model.Todo;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class InMemoryDB {
    private final List<Todo> items = new ArrayList<>();

    @PostConstruct
    void setup() {
        for (int i = 0; i < 10; i++) {
            addTodos(Todo.builder().title("Todo number "+i).author("tony").content("Body number "+i).dateTime(LocalDateTime.now()).build());
        }
    }

    public void addTodos(Todo todo) {
        items.add(todo);
    }

    public List<Todo> getTodos() {
        return items;
    }
}
