package com.example.vertx_todo_app.service;

import com.example.vertx_todo_app.model.Todo;
import com.example.vertx_todo_app.repository.TodoRepository;
import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;

import java.util.List;

public class TodoService {

  private final TodoRepository repository;

  public TodoService(TodoRepository repository) {
    this.repository = repository;
  }

  public Future<List<Todo>> listTodos() {
    return this.repository.findAll();
  }

  public Future<Todo> getTodo(String id) {
    return this.repository.findById(id);
  }

  public Future<Todo> createTodo(Todo todo) {
    return this.repository.save(todo);
  }

  public Future<Todo> updateTodo(String id, JsonObject update) {
    return this.repository.update(id, update);
  }

  public Future<Boolean> deleteTodo(String id) {
    return this.repository.deleteById(id);
  }

  public Future<Todo> attachFile(String id, String attachmentPath) {
    return this.repository.attach(id, attachmentPath);
  }
}
