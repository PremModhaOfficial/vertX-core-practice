package io.vertx.starter.practicles;

import java.util.Collection;
import java.util.LinkedList;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.DeploymentOptions;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;

public class ConcurrentResourceAccess extends AbstractVerticle
{

  private static int instances = 0;
  private int instance_id = 0;
  private static Collection<Integer> instanceIDs = new LinkedList<>();


  public static void main(String[] args)
  {
    System.out.println("BasicHttp.main()");
    var vertx = Vertx.vertx();

    var hookForCompletion = Promise.promise();

    vertx
      .deployVerticle(
        ConcurrentResourceAccess.class.getName(), new DeploymentOptions()
          .setInstances(10)
      )
      .onFailure(Throwable::printStackTrace)
      .onSuccess(result -> {
        System.out.println(result);
        hookForCompletion.complete(result);
      });


    hookForCompletion
      .future()
      .onFailure(Throwable::printStackTrace)
      .onSuccess((res) -> System.out.println(instanceIDs));
  }

  @Override
  public void start(Promise<Void> startPromise) throws Exception
  {
    startPromise.complete();
    instance_id = ++instances;
    System.out.println(instance_id);
    instanceIDs.add(instance_id);
  }
}
