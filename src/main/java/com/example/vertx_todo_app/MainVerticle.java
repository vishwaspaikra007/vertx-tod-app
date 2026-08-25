package com.example.vertx_todo_app;

import com.example.vertx_todo_app.repository.PostgresTodoRepository;
import com.example.vertx_todo_app.repository.TodoRepository;
import com.example.vertx_todo_app.router.TodoRouter;
import com.example.vertx_todo_app.service.TodoService;
import io.vertx.config.ConfigRetriever;
import io.vertx.config.ConfigRetrieverOptions;
import io.vertx.config.ConfigStoreOptions;
import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.core.Vertx;
import io.vertx.core.json.JsonObject;
import io.vertx.ext.web.Router;
import io.vertx.ext.web.handler.BodyHandler;
import io.vertx.ext.web.handler.StaticHandler;
import io.vertx.pgclient.PgBuilder;
import io.vertx.pgclient.PgConnectOptions;
import io.vertx.sqlclient.Pool;
import io.vertx.sqlclient.PoolOptions;

public class MainVerticle extends VerticleBase {

  private static ConfigRetrieverOptions configStores() {
    ConfigStoreOptions defaults =
      new ConfigStoreOptions()
        .setType("file")
        .setFormat("json")
        .setConfig(new JsonObject().put("path", "conf/config.json"))
        .setOptional(true);

    ConfigStoreOptions local =
      new ConfigStoreOptions()
        .setType("file")
        .setFormat("json")
        .setConfig(new JsonObject().put("path", "conf/local.json"))
        .setOptional(true);

    ConfigStoreOptions env = new ConfigStoreOptions().setType("env");

    ConfigStoreOptions sys = new ConfigStoreOptions().setType("sys");

    return new ConfigRetrieverOptions()
      .addStore(defaults)
      .addStore(local)
      .addStore(env)
      .addStore(sys);

  }

  private  static Pool createPgPool(Vertx vertx, JsonObject config) {
    PgConnectOptions connectOptions =
      new PgConnectOptions()
      .setHost(config.getString("DB_HOST"))
      .setPort(config.getInteger("DB_PORT"))
      .setDatabase(config.getString("DB_NAME"))
      .setUser(config.getString("DB_USER"))
      .setPassword(config.getString("DB_PASSWORD"));

    PoolOptions poolOptions = new PoolOptions().setMaxSize(5);

    return PgBuilder.pool()
      .connectingTo(connectOptions)
      .with(poolOptions)
      .using(vertx)
      .build();
  }

  @Override
  public Future<?> start() {
    return ConfigRetriever.create(vertx, configStores()).getConfig().compose(this::startHttpServer);
  }

  public Future<?> startHttpServer(JsonObject config) {
    int PORT = config.getInteger("HTTP_PORT", 8888);

    TodoRepository repository = new PostgresTodoRepository(createPgPool(vertx, config));
    TodoService service = new TodoService(repository);

    Router mainRouter = Router.router(vertx);
    mainRouter.route().handler(BodyHandler.create());
    mainRouter.route("/todos*").subRouter(TodoRouter.create(vertx, service));
    mainRouter.route("/*").handler(StaticHandler.create());

    return vertx
        .createHttpServer()
        .requestHandler(mainRouter)
        .listen(PORT)
        .onSuccess(http -> System.out.print("Http server started on PORT: " + http.actualPort()));
  }
}
