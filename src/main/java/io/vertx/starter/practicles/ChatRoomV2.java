package io.vertx.starter.practicles;

import java.net.InetSocketAddress;
import java.util.HashSet;
import java.util.Set;

import io.vertx.core.DeploymentOptions;
import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.net.NetSocket;
import io.vertx.core.net.SocketAddress;


public class ChatRoomV2
{
  private static final SocketAddress ADDR = SocketAddress.inetSocketAddress(new InetSocketAddress("localhost",
                                                                                                  9090
  ));

  public static void main(String[] args)
  {

    var vertx = Vertx.vertx();
    var server_deployment = vertx.deployVerticle(ChatRoomV2.Server.class.getName());
    var client_deployment = vertx.deployVerticle(ChatRoomV2.Client.class.getName(),
                                                 new DeploymentOptions().setInstances(3)

    );

    Future.all(server_deployment, client_deployment)
          .onFailure(Throwable::printStackTrace);
  }

  public static class Server extends VerticleBase
  {

    private final Set<NetSocket> clients = new HashSet<>();


    @Override
    public Future<?> start() throws Exception
    {
      var server = vertx.createNetServer();

      server.connectHandler(sock -> {
        var client_addr = sock;
        clients.add(client_addr);
        System.out.println(client_addr + " added");

        sock.handler(buffer -> {
          var buff = Buffer.buffer();
          System.out.println("SERVER:: %s".formatted(buffer.copy()));
          buff
              .appendString("[ ")
              .appendString(client_addr.toString())
              .appendString(" ]\n::\n")
              .appendString(buffer.toString());

          boardCast(buff, client_addr);
        }
        );

        sock.closeHandler(v -> {
          clients.remove(client_addr);
        });
      });


      return server.listen(ADDR);
    }

    private void boardCast(Buffer buffer, NetSocket sender)
    {
      clients.stream()
             .filter(address -> !address.equals(sender))
             .forEach(address -> {
               address.write(buffer.copy());
             });
    }
  }

  public static class Client extends VerticleBase
  {
    @Override
    public Future<?> start() throws Exception
    {
      var client = vertx.createNetClient();

      client.connect(ADDR)
            .onFailure(Throwable::printStackTrace)
            .onSuccess(sock -> {
              System.out.println("CONNECTED");
              vertx.setPeriodic(3_000, id -> {
                sock.write("HI time is %s".formatted(System.nanoTime()));
              });

              sock.handler(buffer -> {
                System.out.println(buffer);
              });

            }
            );


      return Future.succeededFuture();
    }

  }
}
