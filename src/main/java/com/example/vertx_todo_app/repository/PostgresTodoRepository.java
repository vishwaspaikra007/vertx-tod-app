package com.example.vertx_todo_app.repository;

import com.example.vertx_todo_app.model.Todo;
import io.vertx.core.Future;
import io.vertx.core.json.JsonObject;
import io.vertx.sqlclient.Pool;
import io.vertx.sqlclient.Row;
import io.vertx.sqlclient.RowSet;
import io.vertx.sqlclient.Tuple;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PostgresTodoRepository implements TodoRepository {

  private final Pool pool;

  public PostgresTodoRepository(Pool pool) {
    this.pool = pool;
  }

  private static Todo toTodo(Row row) {
    return new Todo(
      row.getUUID("id").toString(),
      row.getString("title"),
      row.getBoolean("done"),
      row.getString("attachment")
    );
  }

  private static Todo firstOrNull(RowSet<Row> rows) {
    var it = rows.iterator();
    return it.hasNext() ? toTodo(it.next()): null;
  }

  @Override
  public Future<List<Todo>> findAll() {
    return pool
      .query("SELECT id, title, done, attachment FROM todos")
      .execute()
      .map(rows -> {
        List<Todo> todos = new ArrayList<>();
        rows.forEach(row -> todos.add(toTodo(row)));
        return todos;
      });
  }

  @Override
  public Future<Todo> findById(String id) {
    return pool
      .preparedQuery("SELECT id, title, done, attachment from todos WHERE id = $1")
      .execute(Tuple.of(UUID.fromString(id)))
      .map(PostgresTodoRepository::firstOrNull);
  }

  @Override
  public Future<Todo> save(Todo todo) {
    UUID id = UUID.randomUUID();
    return pool
      .preparedQuery("INSERT INTO todos (id, title, done) VALUES ($1, $2, false)"
        + "RETURNING id, title, done, attachment")
      .execute(Tuple.of(id, todo.title()))
      .map(rows -> toTodo(rows.iterator().next()));
  }

  @Override
  public Future<Todo> update(String id, JsonObject updates) {
    return findById(id)
      .compose(existing -> {
        if(existing == null) return Future.succeededFuture();
        String title = updates.getString("title", existing.title());
        Boolean done = updates.getBoolean("done", existing.done());

        return pool
          .preparedQuery("UPDATE todos set title=$1, done=$2 WHERE id=$3"
            + "RETURNING id, title, done, attachment")
          .execute(Tuple.of(title, done, id))
          .map(rows -> toTodo(rows.iterator().next()));
      });
  }

  @Override
  public Future<Boolean> deleteById(String id) {
    return pool
      .preparedQuery("DELETE FROM todos WHERE id = $1")
      .execute(Tuple.of(UUID.fromString(id)))
      .map(rows -> rows.rowCount() > 0);
  }

  @Override
  public Future<Todo> attach(String id, String attachment) {
    return pool
      .preparedQuery("UPDATE todos SET attachment=$1 WHERE id=$2" +
        "RETURNING id, title, done, attachment")
      .execute(Tuple.of(attachment,id))
      .map(PostgresTodoRepository::firstOrNull);
  }
}
