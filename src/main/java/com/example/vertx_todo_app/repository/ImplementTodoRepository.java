package com.example.vertx_todo_app.repository;
import io.vertx.core.json.JsonObject;

import java.util.*;

public class ImplementTodoRepository implements TodoRepository {
  private final Map<String, JsonObject> todos = new LinkedHashMap<>();

  @Override
  public List<JsonObject> findAll() {
    return new ArrayList<>(todos.values());
  }

  @Override
  public JsonObject findbyId(String id) {
    return todos.get(id);
  }

  @Override
  public JsonObject save(JsonObject todo) {
    String uuid = UUID.randomUUID().toString();
    JsonObject stored = todo.copy().put("id", uuid).put("done", false);
    todos.put("id", stored);
    return stored;
  }

  @Override
  public JsonObject update(String id, JsonObject updates) {
    JsonObject todo = todos.get(id);
    if(todo == null) return null;
    todo.mergeIn((updates));
    return todo;
  }

  @Override
  public Boolean deleteById(String id) {
    return todos.remove(id) != null;
  }
}
