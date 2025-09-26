package io.vertx.starter.practicles.project3.fileServer;

import static io.vertx.starter.practicles.project3.fileServer.Const.SERVER_ADDR;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.core.Vertx;
import io.vertx.core.net.NetSocket;

public class Server extends VerticleBase
{

  @Override
  public Future<?> start() throws Exception
  {
    var server = vertx.createNetServer()
                      .connectHandler(this::configureNetSocket);


    return server.listen();
  }


  private void configureNetSocket(NetSocket socket)
  {
    // name
    final var socketAddress = socket.remoteAddress().toString();

    // Connection
    System.out.printf("Connected to `%s`%n", socketAddress);

    // Disconnecting
    socket.closeHandler(void_ -> {
      System.out.printf("Disconnected from `%s`%n", socketAddress);
    });

    // TODO:
    // handler for communication ECHO for now
    socket.handler(buffer -> {
      System.out.println(socketAddress + " :: " + buffer.toString());
    }) ;

    socket.exceptionHandler(Throwable::printStackTrace);

  }


  public static void main(String[] args)
  {
    var vertx = Vertx.vertx();
    vertx.deployVerticle(new Server());
  }

}
