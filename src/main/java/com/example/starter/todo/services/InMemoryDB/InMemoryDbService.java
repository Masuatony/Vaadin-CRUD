package com.example.starter.todo.services.InMemoryDB;

import com.example.starter.todo.model.Todo;
import com.example.starter.todo.repo.InMemoryDB;
import com.example.starter.todo.services.DbService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
@Profile("dev")
public class InMemoryDbService implements DbService {

    private final InMemoryDB inMemoryDB;

    @PostConstruct
    void setup() {
        log.info("================= init in memory db ==============");
        for (int i = 0; i < 10; i++) {
            addTodos(Todo.builder().title("Todo number "+i).author("tony").content("Body number "+i).dateTime(LocalDateTime.now()).build());
        }
    }

    @Override
    public List<Todo> getAllItems() {
        return inMemoryDB.getTodos();
    }

    @Override
    public void deleteTodos(Set<Todo> todos) {
     inMemoryDB.getTodos().removeAll(todos);
    }

    @Override
    public void addTodos(Todo todo) {
        inMemoryDB.addTodos(todo);
    }
}
