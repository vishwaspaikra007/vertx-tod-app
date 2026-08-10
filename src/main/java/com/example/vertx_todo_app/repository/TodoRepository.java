package com.example.vertx_todo_app.repository;

import com.example.vertx_todo_app.model.Todo;
import io.vertx.core.json.JsonObject;

import java.util.List;

public interface TodoRepository {
  List<Todo> findAll();

  Todo findById(String id);

  Todo save(Todo todo);

  Todo update(String id, JsonObject updates);

  Boolean deleteById(String id);

  Todo attach(String id, String attachment);
}
