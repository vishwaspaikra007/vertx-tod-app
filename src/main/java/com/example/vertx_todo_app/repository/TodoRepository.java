package com.example.vertx_todo_app.repository;

import io.vertx.core.json.JsonObject;
import java.util.List;

public interface TodoRepository {
  List<JsonObject> findAll();

  JsonObject findbyId(String id);

  JsonObject save(JsonObject todo);

  JsonObject update(String id, JsonObject updates);

  Boolean deleteById(String id);
}
