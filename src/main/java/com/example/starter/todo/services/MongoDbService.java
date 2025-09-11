package com.example.starter.todo.services;

import com.example.starter.todo.model.Todo;
import com.example.starter.todo.repo.TodoRepo;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
@Slf4j
@RequiredArgsConstructor
@Primary
@Profile("prod")
public class MongoDbService implements DbService{
    private final TodoRepo repo;

    @PostConstruct
    void setup() {
        log.info("================= init in mongo db ==============");
        if(getAllItems().isEmpty()){
            log.info("================ db empty ======================");
            for (int i = 0; i < 10; i++) {
                addTodos(Todo.builder().title("Todo number "+i).author("wing").content("Body number "+i).dateTime(LocalDateTime.now()).build());
            }
        }

    }
    @Override
    public List<Todo> getAllItems() {
        return StreamSupport.stream(repo.findAll().spliterator(), false).collect(Collectors.toList());
    }

    @Override
    public void deleteTodos(Set<Todo> todos) {
       repo.deleteAll(todos);
    }

    @Override
    public void addTodos(Todo todo) {
        repo.save(todo);
    }
}
