package com.example.vertx_todo_app.router;

import com.example.vertx_todo_app.model.Todo;
import com.example.vertx_todo_app.service.TodoService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.http.ServerWebSocket;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.FileUpload;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.RoutingContext;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class TodoRouter {
  private static final Set<ServerWebSocket> subscribers = ConcurrentHashMap.newKeySet();

  private static Future<Todo> validate(Todo todo) {
    if (todo == null || todo.title() == null || todo.title().isBlank()) {
      return Future.failedFuture(new IllegalArgumentException("title is required"));
    }
    return Future.succeededFuture(todo);
  }

  private static void broadcast(Set<ServerWebSocket> subscribers, JsonObject payload) {
    String message = payload.encode();
    for (ServerWebSocket ws : subscribers) {
      ws.writeTextMessage(message);
    }
  }

  private static void fail(RoutingContext ctx, int status, String message) {
    ctx.response()
      .setStatusCode(status)
      .end(new JsonObject().put("error", message).encode());
  }

  public static Router create(Vertx vertx, TodoService service) {
    Router router = Router.router(vertx);

    try {
      vertx.fileSystem().mkdirBlocking("attachments");
    } catch (Exception ignored) {

    }

    router
      .get("/stream")
      .handler(
        ctx -> {
          ctx.request()
            .toWebSocket()
            .onSuccess(
              ws -> {
                subscribers.add(ws);
                ws.closeHandler(v -> subscribers.remove(ws));
              })
            .onFailure(err -> ctx.response().setStatusCode(400).end());
        });

    router
      .get("/")
      .handler(
        ctx ->
          service
            .listTodos()
            .onSuccess(ctx::json)
            .onFailure(err -> fail(ctx, 500, err.getMessage())));

    router
      .post("/")
      .handler(
        ctx -> {
          Future<Todo> parsed;
          try {
            parsed = Future.succeededFuture(ctx.body().asPojo(Todo.class));
          } catch (Exception err) {
            parsed =
              Future.failedFuture(
                new IllegalArgumentException("invalid request body" + err.getMessage()));
          }

          parsed
            .compose(TodoRouter::validate)
            .compose(service::createTodo)
            .onSuccess(
              todo -> {
                ctx.response().setStatusCode(201);
                ctx.json(todo);
                broadcast(
                  subscribers,
                  new JsonObject()
                    .put("event", "created")
                    .put("todo", JsonObject.mapFrom(todo)));
              })
            .onFailure(err -> fail(ctx, 400, err.getMessage()));
        });

    router
      .get("/:id")
      .handler(
        ctx ->
          service
            .getTodo(ctx.pathParam("id"))
            .onSuccess(
              todo -> {
                if (todo == null) {
                  ctx.response().setStatusCode(404).end();
                  return;
                }
                ctx.json(todo);
              })
            .onFailure(err -> fail(ctx, 500, err.getMessage())));

    router
      .put("/:id")
      .handler(
        ctx ->
          service
            .updateTodo(ctx.pathParam("id"), ctx.body().asJsonObject())
            .onSuccess(
              updated -> {
                if (updated == null) {
                  ctx.response().setStatusCode(404).end();
                  return;
                }
                ctx.json(updated);
                broadcast(
                  subscribers,
                  new JsonObject()
                    .put("event", "updated")
                    .put("todo", JsonObject.mapFrom(updated)));
              })
            .onFailure(err -> fail(ctx, 500, err.getMessage())));

    router
      .delete("/:id")
      .handler(
        ctx -> {
          String id = ctx.pathParam("id");
          service
            .deleteTodo(id)
            .onSuccess(
              deleted -> {
                if (!deleted) {
                  ctx.response().setStatusCode(404).end();
                  return;
                }
                ctx.response().setStatusCode(204).end();
                broadcast(
                  subscribers,
                  new JsonObject().put("event", "deleted").put("id", id));
              })
            .onFailure(err -> fail(ctx, 500, err.getMessage()));
        });

    router
      .post("/:id/attachment")
      .handler(
        ctx -> {
          String id = ctx.pathParam("id");
          List<FileUpload> uploads = ctx.fileUploads();

          service
            .getTodo(id)
            .compose(
              todo -> {
                if (todo == null) {
                  return Future.failedFuture(
                    new IllegalArgumentException("todo not found"));
                }
                if (uploads.isEmpty()) {
                  return Future.failedFuture(
                    new IllegalArgumentException("no file uploaded"));
                }
                FileUpload upload = uploads.get(0);
                String destPath = "attachments/" + id + "-" + upload.fileName();
                return vertx
                  .fileSystem()
                  .readFile(upload.uploadedFileName())
                  .compose(buffer -> vertx.fileSystem().writeFile(destPath, buffer))
                  .map(v -> destPath);
              })
            .compose(destPath -> service.attachFile(id, destPath))
            .onSuccess(ctx::json)
            .onFailure(err -> fail(ctx, 400, err.getMessage()));
        });

    router
      .get("/:id/attachment")
      .handler(
        ctx ->
          service
            .getTodo(ctx.pathParam("id"))
            .onSuccess(
              todo -> {
                if (todo == null || todo.attachment() == null) {
                  ctx.response().setStatusCode(404).end();
                  return;
                }
                ctx.response().sendFile(todo.attachment());
              })
            .onFailure(err -> fail(ctx, 500, err.getMessage())));

    return router;
  }
}
