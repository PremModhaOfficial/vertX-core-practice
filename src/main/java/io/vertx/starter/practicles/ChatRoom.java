package io.vertx.starter.practicles;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.core.Vertx;
import io.vertx.core.net.NetClient;
import io.vertx.core.net.NetSocket;
import io.vertx.core.net.SocketAddress;

public class ChatRoom
{

  private static final SocketAddress ADDRESS = SocketAddress.inetSocketAddress(9090, "localhost");
  private static final int TOTAL_CLIENTS = 5;

  public static void main(String[] args)
  {
    var vertx = Vertx.vertx();
    var server = vertx.deployVerticle(ChatRoom.Server.class.getName());
    var clients = vertx.deployVerticle(ChatRoom.ClientsManager.class.getName());


    vertx.setTimer(30_000, id -> vertx.undeploy(server.result()));
  }

  private static class Server extends VerticleBase
  {

    private Set<NetSocket> clients;

    @Override
    public Future<?> start()
    {
      var server = vertx
                        .createNetServer()
                        .connectHandler(socket -> {
                          clients.add(socket);
                          socket.write(
                                       "Welcome %s".formatted(socket.remoteAddress().toString())
                          );

                          socket.handler(buffer -> {
                            clients
                                   .stream()
                                   .filter(skt -> !skt.equals(socket))
                                   .forEach(skt -> skt.write(buffer.copy()));
                          });
                        });

      return server.listen(ADDRESS);
    }
  }

  private static class ClientsManager extends VerticleBase
  {

    private static final Set<Future<String>> client_now = new HashSet<>();
    private long cleaneeID;

    @Override
    public Future<?> start() throws Exception
    {
      while (client_now.size() < TOTAL_CLIENTS)
      {
        client_now.add(vertx.deployVerticle(Client.class.getName()));
      }

      cleaneeID = vertx.setPeriodic(0, 5_000, id -> {
        if (client_now.size() > 0)
        {
          if (new Random().nextInt(10) < 3)
          {
            var client = client_now.iterator().next().result();
            vertx.undeploy(client);
          }
        }
        else
        {
          clear();
        }
      });


      return Future.succeededFuture();
    }

    private void clear()
    {
      vertx.cancelTimer(cleaneeID);
    }

    private static class Client extends VerticleBase
    {

      private NetClient client;

      @Override
      public Future<?> start() throws Exception
      {
        client = vertx.createNetClient();

        var clientC = client.connect(ADDRESS);

        clientC.onFailure(Throwable::printStackTrace);
        clientC.onSuccess(socket -> vertx.setPeriodic(1_000, id -> socket.write("HI %s".formatted(System.nanoTime())))
        );
        return clientC;
      }
    }
  }
}
