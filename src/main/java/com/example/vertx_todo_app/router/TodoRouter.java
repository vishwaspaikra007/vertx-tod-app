package com.example.vertx_todo_app.router;

import com.example.vertx_todo_app.model.Todo;
import com.example.vertx_todo_app.service.TodoService;
import io.vertx.core.Future;
import io.vertx.core.Vertx;
import io.vertx.core.http.ServerWebSocket;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.FileUpload;
import io.vertx.ext.web.Router;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class TodoRouter {
  private static final Set<ServerWebSocket> subscribers = ConcurrentHashMap.newKeySet();

  private static Future<Todo> validate(Todo todo) {
    if(todo == null || todo.title() == null || todo.title().isBlank()) {
      return Future.failedFuture(new IllegalArgumentException("title is required"));
    }
    return Future.succeededFuture(todo);
  }

  private static void broadcast(Set<ServerWebSocket> subscribers, JsonObject payload) {
    String message = payload.encode();
    for(ServerWebSocket ws: subscribers) {
      ws.writeTextMessage(message);
    }
  }

  public static Router create(Vertx vertx, TodoService service) {
    Router router = Router.router(vertx);

    try {
      vertx.fileSystem().mkdirBlocking("attachments");
    } catch (Exception ignored) {

    }

    router
      .get("/stream")
        .handler(ctx -> {
          ctx.request().toWebSocket()
            .onSuccess(ws -> {
              subscribers.add(ws);
              ws.closeHandler(v -> subscribers.remove(ws));
            })
            .onFailure(err -> ctx.response().setStatusCode(400).end());
        });

    router
        .get("/")
        .handler(
            ctx -> {
              ctx.json(service.listTodos());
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
                    broadcast(subscribers, new JsonObject().put("event", "created").put("todo", todo));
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
              broadcast(subscribers, new JsonObject().put("event", "updated").put("todo", JsonObject.mapFrom(updated)));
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
              broadcast(subscribers, new JsonObject().put("event", "deleted").put("id", ctx.pathParam("id")));
            });

    router
      .post("/:id/attachment")
      .handler(ctx -> {
        String id = ctx.pathParam("id");

        if(service.getTodo(id) == null) {
          ctx.response().setStatusCode(400).end();
          return;
        }

        List<FileUpload> uploads = ctx.fileUploads();
        if(uploads.isEmpty()) {
          ctx.response()
            .setStatusCode(400)
            .end(new JsonObject().put("error", "no file uploaded").encode());
          return;
        }

        FileUpload upload = uploads.get(0);
        String destPath = "attachments/" + id + "-" + upload.fileName();

        vertx
          .fileSystem()
          .readFile(upload.uploadedFileName())
          .compose(buffer -> vertx.fileSystem().writeFile(destPath, buffer))
          .onSuccess(v -> ctx.json(service.attachFile(id, destPath)))
          .onFailure(
            err ->
            ctx.response().setStatusCode(500).end(new JsonObject().put("error", err.getMessage()).encode()));
      });

    router.get("/:id/attachment")
      .handler(ctx -> {
        String id = ctx.pathParam("id");
        Todo todo = service.getTodo(id);
        if(todo == null) {
          ctx.response().setStatusCode(400).end();
          return;
        }
        ctx.response().sendFile(todo.attachment());
      });

    return router;
  }
}
