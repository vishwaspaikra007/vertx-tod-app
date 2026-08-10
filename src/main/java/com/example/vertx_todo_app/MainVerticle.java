package com.example.vertx_todo_app;

import com.example.vertx_todo_app.repository.InMemoryTodoRepository;
import com.example.vertx_todo_app.repository.TodoRepository;
import com.example.vertx_todo_app.router.TodoRouter;
import com.example.vertx_todo_app.service.TodoService;
import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.handler.BodyHandler;
import io.vertx.ext.web.handler.StaticHandler;

public class MainVerticle extends VerticleBase {

  @Override
  public Future<?> start() {

    TodoRepository repository = new InMemoryTodoRepository();
    TodoService service = new TodoService(repository);

    Router mainRouter = Router.router(vertx);
    mainRouter.route().handler(BodyHandler.create());
    mainRouter.route("/todos*").subRouter(TodoRouter.create(vertx, service));
    mainRouter.route("/*").handler(StaticHandler.create());

    return vertx
        .createHttpServer()
        .requestHandler(mainRouter)
        .listen(8888)
        .onSuccess(http -> System.out.print("Htttp server started on PORT: 8888"));
  }
}
