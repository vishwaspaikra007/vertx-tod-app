package com.example.vertx_todo_app.service;

import com.example.vertx_todo_app.repository.TodoRepository;
import io.vertx.core.json.JsonObject;

import java.util.List;

public class TodoService {

  private final TodoRepository repository;

  public TodoService(TodoRepository repository) {
    this.repository = repository;
  }

  public List<JsonObject> listTodos() {
    return this.repository.findAll();
  }

  public  JsonObject getTodo(String id) {
    return this.repository.findbyId(id);
  }

  public JsonObject createTodo(JsonObject todo) {
    return this.repository.save(todo);
  }

  public JsonObject updateTodo(String id, JsonObject update) {
    return this.repository.update(id, update);
  }

  public Boolean deleteTodo(String id) {
    return this.repository.deleteById((id));
  }
}
