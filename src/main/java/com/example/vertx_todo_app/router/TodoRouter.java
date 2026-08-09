package com.example.vertx_todo_app.router;

import com.example.vertx_todo_app.model.Todo;
import com.example.vertx_todo_app.service.TodoService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;

public class TodoRouter {
  private static Future<Todo> validate(Todo todo) {
    if(todo == null || todo.title() == null || todo.title().isBlank()) {
      return Future.failedFuture(new IllegalArgumentException("title is required"));
    }
    return Future.succeededFuture(todo);
  }

  public static Router create(Vertx vertx, TodoService service) {
    Router router = Router.router(vertx);

    router
        .get("/")
        .handler(
            ctx -> {
              vertx.executeBlocking(() -> {
                try {
                  Thread.sleep(3000); // blocks the event loop for 3s — DO NOT do this in real code
                } catch (InterruptedException e) {
                  Thread.currentThread().interrupt();
                }
                return service.listTodos();
              }, false)
                .onSuccess(todos -> ctx.json(new JsonArray(todos)))
                .onFailure(err -> ctx.response()
                  .setStatusCode(400)
                  .end(new JsonObject().put("error", err.getMessage()).encode()));
            });

    router
        .post("/")
        .handler(
            ctx -> {
              Future<Todo> parsed;
              try {
                parsed = Future.succeededFuture(ctx.body().asPojo(Todo.class));
              } catch (Exception err) {
                parsed = Future.failedFuture(new IllegalArgumentException("invalid request body" + err.getMessage()));
              }

              parsed
                .compose(TodoRouter::validate)
                .compose(valid -> Future.succeededFuture(service.createTodo(valid)))
                .onSuccess(
                  todo -> {
                    ctx.response().setStatusCode(201);
                    ctx.json(todo);
                  })
                .onFailure(err -> ctx.response()
                  .setStatusCode(400)
                  .end(new JsonObject().put("error", err.getMessage()).encode()));
            });

    router
        .get("/:id")
        .handler(
            ctx -> {
              String id = ctx.pathParam("id");
              Todo todo = service.getTodo(id);
              if (todo == null) {
                ctx.response().setStatusCode(404).end();
                return;
              }
              ctx.json(todo);
            });

    router
        .put("/:id")
        .handler(
            ctx -> {
              Todo updated =
                  service.updateTodo(ctx.pathParam("id"), ctx.body().asJsonObject());
              if (updated == null) {
                ctx.response().setStatusCode(404).end();
                return;
              }
              ctx.json(updated);
            });

    router
        .delete("/:id")
        .handler(
            ctx -> {
              if (!service.deleteTodo((ctx.pathParam("id")))) {
                ctx.response().setStatusCode(404).end();
                return;
              }
              ctx.response().setStatusCode(204).end();
            });

    return router;
  }
}
