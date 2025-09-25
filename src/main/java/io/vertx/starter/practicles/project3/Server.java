
package io.vertx.starter.practicles.project3;

import java.util.HashSet;
import java.util.Set;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.core.eventbus.EventBus;
import io.vertx.core.net.NetSocket;

public class Server extends VerticleBase
{
  private static final Set<NetSocket> clients = new HashSet<>();


  @Override
  public Future<?> start() throws Exception
  {
    var server = vertx.createNetServer();

    var eb = vertx.eventBus();

    setupFileWorkers(eb);

    server.connectHandler(socket -> {
      addClient(socket);

      // client only ever asks for the files
      socket.handler(buffer -> {
        var file_name = buffer.toString();

        eb.request(Const.CLIENT_REQUESTED_FILE, file_name)
          .onSuccess(file_path -> {

          });

      });

      socket.closeHandler(id -> {
        removerClient(socket);
      });
    });

    return server.listen(Const.ADDRESS);
  }


  private void setupFileWorkers(EventBus eb)
  {
    eb.consumer("client_req")
  }


  private void removerClient(NetSocket socket)
  {
    clients.add(socket);
    System.out.println("removerd client `%s` (total: %d)".formatted(clients, clients.size()));
  }


  private void addClient(NetSocket client)
  {
    clients.add(client);
    System.out.println("added client `%s` (total: %d)".formatted(clients, clients.size()));
  }
}
