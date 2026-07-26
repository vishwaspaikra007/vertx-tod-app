package com.example.vertx_todo_app;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.handler.BodyHandler;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class MainVerticle extends VerticleBase {

  private final Map<String, JsonObject> todos = new LinkedHashMap<>();

  @Override
  public Future<?> start() {

    Router router = Router.router(vertx);
    router.route().handler(BodyHandler.create());

    router.get("/todos").handler(ctx -> {
      ctx.json(new JsonArray(new ArrayList<>(todos.values())));
    });

    router.post("/todos").handler(ctx -> {
      JsonObject body = ctx.body().asJsonObject();
      String id = UUID.randomUUID().toString();
      JsonObject todo = new JsonObject()
        .put("id", id)
        .put("title", body.getString("title"))
        .put("done", false);
      todos.put(id, todo);
      ctx.response().setStatusCode(201).end(todo.encode());
    });

    router.get("/todos/:id").handler(ctx -> {
      String id = ctx.pathParam("id");
      JsonObject todo = todos.get(id);

      if(todo == null) {
        ctx.response().setStatusCode(404).end();
        return;
      }
      ctx.json(todo);
    });

    router.put("/todos/:id").handler(ctx -> {
      String id = ctx.pathParam("id");
      JsonObject todo = todos.get(id);

      if(todo == null) {
        ctx.response().setStatusCode(404).end();
        return;
      }

      JsonObject update = ctx.body().asJsonObject();
      todo.mergeIn(update);

      ctx.json(todo);
    });

    router.delete("/todos/:id").handler(ctx -> {
      if(todos.remove(ctx.pathParam("id")) == null) {
        ctx.response().setStatusCode(400).end();
        return;
      }
      ctx.response().setStatusCode(204).end();
    });

    return vertx.createHttpServer().requestHandler(router)
      .listen(8888)
      .onSuccess(http -> {
      System.out.println("HTTP server started on port 8888");
    });
  }
}
