package io.vertx.starter;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;

public class MainVerticle extends AbstractVerticle
{

  public static void main(String[] args)
  {
    var vertx = Vertx.vertx();
    vertx.deployVerticle(MainVerticle.class.getName());
  }

  @Override
  public void start(Promise<Void> startPromise)
  {
    vertx.createHttpServer().requestHandler(request -> request.response()
                                                              .putHeader("content-type", "text/plain")
                                                              .end("<h1>prem</h1>")).listen(8080, "localhost")
    ;
  }
}
