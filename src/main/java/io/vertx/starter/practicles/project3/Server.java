
package io.vertx.starter.practicles.project3;

import java.util.HashSet;
import java.util.Set;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.core.eventbus.EventBus;
import io.vertx.core.eventbus.Message;
import io.vertx.core.file.FileSystem;
import io.vertx.core.net.NetSocket;

public class Server extends VerticleBase
{
  private static final Set<NetSocket> clients = new HashSet<>();
  private static FileSystem fs;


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
    eb.consumer(Const.CLIENT_REQUESTED_FILE, message -> findFilePath(message));
  }


  private Object findFilePath(Message<Object> message)
  {
    var file_name = message.body().toString();
    System.out.println("Server.findFilePath()");
    System.out.println("file_name = " + file_name);

    // find file
    fs = vertx.fileSystem();
    var file = fs.createFile(file_name);

    fs.exists(file_name);

    return file_name;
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
