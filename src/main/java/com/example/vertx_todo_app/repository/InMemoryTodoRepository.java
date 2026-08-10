package com.example.vertx_todo_app.repository;

import com.example.vertx_todo_app.model.Todo;
import io.vertx.core.json.JsonObject;

import java.util.*;

public class InMemoryTodoRepository implements TodoRepository {
  private final Map<String, Todo> todos = new LinkedHashMap<>();

  @Override
  public List<Todo> findAll() {
    return new ArrayList<>(todos.values());
  }

  @Override
  public Todo findById(String id) {
    return todos.get(id);
  }

  @Override
  public Todo save(Todo todo) {
    String uuid = UUID.randomUUID().toString();
    Todo stored = new Todo(uuid, todo.title(), false);
    todos.put(uuid, stored);
    return stored;
  }

  @Override
  public Todo update(String id, JsonObject updates) {
    Todo existing = todos.get(id);
    if (existing == null) return null;
    Todo merged = new Todo(
      existing.id(),
      updates.getString("title", existing.title()),
      updates.getBoolean("done", existing.done()));
    todos.put(id, merged);
    return merged;
  }

  @Override
  public Boolean deleteById(String id) {
    return todos.remove(id) != null;
  }

  @Override
  public Todo attach(String id, String attachmentPath) {
    Todo existing = todos.get(id);
    if(existing == null) return null;
    Todo updated = new Todo(existing.id(), existing.title(), existing.done(), attachmentPath);
    todos.put(id, updated);
    return updated;
  }
}
