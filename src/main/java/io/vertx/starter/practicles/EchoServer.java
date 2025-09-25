package io.vertx.starter.practicles;

import io.vertx.core.AbstractVerticle;
import io.vertx.core.Future;
import io.vertx.core.Promise;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.net.NetSocket;
import io.vertx.core.net.SocketAddress;
import lombok.extern.slf4j.Slf4j;

import java.net.InetSocketAddress;


@Slf4j
public class EchoServer
{

  private static final int port = 9099;
  private static final SocketAddress address = SocketAddress.inetSocketAddress(new InetSocketAddress("localhost",
                                                                                                     port
  ));

  public static void main(String[] args)
  {

    var vertx = Vertx.vertx();

    Future.all(
            vertx.deployVerticle(Server.class.getName()),
            vertx.deployVerticle(Client.class.getName())
          )
          .onFailure(Throwable::printStackTrace)
          .onSuccess(System.out::println)
    ;


  }


  public static class Server extends AbstractVerticle
  {
    @Override
    public void start(Promise<Void> startPromise)
    {
      vertx
        .createNetServer()
        .connectHandler(socket -> {
          System.out.println("Server Connected with client at: " + socket.remoteAddress());
          registerHandlers(socket);
        })
        .listen(address)
        .onFailure(Throwable::printStackTrace)
      ;

    }

    private void registerHandlers(NetSocket socket)
    {
      socket
        .handler(buffer -> {
          System.out.println("Received: " + buffer);
          socket.write("ECHO" + buffer.toString());
        })
      ;
    }
  }

  public static class Client extends AbstractVerticle
  {
    @Override
    public void start(Promise<Void> startPromise)
    {
      var client = vertx
        .createNetClient()
        .connect(address)
        .onFailure(Throwable::printStackTrace)
        ;

      client.onComplete((result, failure) -> {
        if (failure != null)
        {
          failure.printStackTrace();
        }
        if (result != null)
        {
          System.out.println("Connected to server");
          vertx.setPeriodic(3_000, l -> result.write(Buffer.buffer("Hi @%s".formatted(System.nanoTime()))));

          result.handler(buffer -> {
            System.out.println("Client Received: " + buffer);
          });


          startPromise.complete();
        }
      });
    }
  }
}
