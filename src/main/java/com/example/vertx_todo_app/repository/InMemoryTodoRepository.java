package com.example.vertx_todo_app.repository;

import com.example.vertx_todo_app.model.Todo;
import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;

import java.util.*;

public class InMemoryTodoRepository implements TodoRepository {
  private final Map<String, Todo> todos = new LinkedHashMap<>();

  @Override
  public Future<List<Todo>> findAll() {
    return Future.succeededFuture(new ArrayList<>(todos.values()));
  }

  @Override
  public Future<Todo> findById(String id) {
    return Future.succeededFuture(todos.get(id));
  }

  @Override
  public Future<Todo> save(Todo todo) {
    String uuid = UUID.randomUUID().toString();
    Todo stored = new Todo(uuid, todo.title(), false);
    todos.put(uuid, stored);
    return Future.succeededFuture(stored);
  }

  @Override
  public Future<Todo> update(String id, JsonObject updates) {
    Todo existing = todos.get(id);
    if (existing == null) return Future.succeededFuture();
    Todo merged =
      new Todo(
        existing.id(),
        updates.getString("title", existing.title()),
        updates.getBoolean("done", existing.done()),
        existing.attachment());
    todos.put(id, merged);
    return Future.succeededFuture(merged);
  }

  @Override
  public Future<Boolean> deleteById(String id) {
    return Future.succeededFuture(todos.remove(id) != null);
  }

  @Override
  public Future<Todo> attach(String id, String attachmentPath) {
    Todo existing = todos.get(id);
    if (existing == null) return Future.succeededFuture();
    Todo updated = new Todo(existing.id(), existing.title(), existing.done(), attachmentPath);
    todos.put(id, updated);
    return Future.succeededFuture(updated);
  }
}
