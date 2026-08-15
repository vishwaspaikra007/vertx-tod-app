package com.example.vertx_todo_app.repository;

import com.example.vertx_todo_app.model.Todo;
import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;

import java.util.List;

public interface TodoRepository {
  Future<List<Todo>> findAll();

  Future<Todo> findById(String id);

  Future<Todo> save(Todo todo);

  Future<Todo> update(String id, JsonObject updates);

  Future<Boolean> deleteById(String id);

  Future<Todo> attach(String id, String attachment);
}
