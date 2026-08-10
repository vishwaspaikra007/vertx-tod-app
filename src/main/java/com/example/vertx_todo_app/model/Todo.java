package com.example.vertx_todo_app.model;

public record Todo(String id, String title, boolean done, String attachment) {
  public Todo(String id, String title, boolean done) {
    this(id, title, done, null);
  }
}
