
package io.vertx.starter.practicles.project3.fileServer;

import static io.vertx.starter.practicles.project3.fileServer.Const.SERVER_ADDR;

import java.util.Scanner;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.core.Vertx;
import io.vertx.core.net.NetSocket;

public class Client extends VerticleBase
{
  private static final Scanner SC = new Scanner(System.in);

  public static void main(String[] args)
  {
    var vertx = Vertx.vertx();
    vertx.deployVerticle(new Client());
  }

  @Override
  public Future<?> start() throws Exception
  {
    var client = vertx.createNetClient();
    var a = client.connect(SERVER_ADDR)
                  .onFailure(Throwable::printStackTrace)
                  .onSuccess(this::configureSocket);
    return Future.succeededFuture();
  }

  private NetSocket configureSocket(NetSocket conn)
  {
    System.out.println("Connected");
    conn.closeHandler((_ignore) -> System.out.println("DISCONNECTED"));

    conn.handler(System.out::println);

    // Interactive commnucatiion
    userLoop(conn);

    return conn;
  }

  private void userLoop(NetSocket conn)
  {
    while (true)
    {
      System.out.println("Enter filename");
      var filename = SC.nextLine();
      conn.write(filename);


    }
  }
}
