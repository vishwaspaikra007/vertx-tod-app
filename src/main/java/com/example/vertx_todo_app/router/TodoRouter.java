package com.example.vertx_todo_app.router;

import com.example.vertx_todo_app.service.TodoService;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;

public class TodoRouter {
  public static Router create(Vertx vertx, TodoService service) {
    Router router = Router.router(vertx);

    router.get("/").handler(ctx -> ctx.json(new JsonArray(service.listTodos()) {}));

    router
        .post("/")
        .handler(
            ctx -> {
              JsonObject body = ctx.body().asJsonObject();
              JsonObject todo = service.createTodo(body);
              ctx.response().setStatusCode(201).end(todo.encode());
            });

    router
        .get("/:id")
        .handler(
            ctx -> {
              String id = ctx.pathParam("id");
              JsonObject todo = service.getTodo(id);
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
              JsonObject updated =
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
