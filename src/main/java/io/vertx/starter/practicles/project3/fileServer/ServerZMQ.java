package io.vertx.starter.practicles.project3.fileServer;

import io.vertx.core.eventbus.impl.CodecManager;
import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMQ;
import org.zeromq.ZMsg;

import io.vertx.core.Future;
import io.vertx.core.VerticleBase;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;

import java.io.*;

public class ServerZMQ extends VerticleBase
{

  private static ZMQ.Socket client;

  public static void main(String[] args)
  {

    try (var ctx = new ZContext())
    {

      var vertx = Vertx.vertx();
      vertx.deployVerticle(new ServerZMQ());

      client = ctx.createSocket(SocketType.REP);
      client.bind(Const.SERVER_ADDR);

      while (!Thread.currentThread().isInterrupted())
      {
        var msg = ZMsg.recvMsg(client);
        System.out.println(msg.toString());
        if (msg == null)
        {
          msg = new ZMsg();
          msg.append("NO NAME");
          msg.send(client);

          msg.destroy();
          msg = null;

          continue;

        }

        vertx.eventBus().send(Event.FILE_REQUESTED.toString(), msg.getLast().toString());
      }
    }
  }

  @Override
  public Future<?> start() throws Exception
  {
    var eb = vertx.eventBus();

    eb.<String>consumer(Event.FILE_REQUESTED.toString(), message -> {
                          var zmq_msg = message.body();
                          System.out.println("fileName = " + zmq_msg);
                          try
                          {
                            makeFile(zmq_msg);
                          }
                          catch (IOException e)
                          {
                            throw new RuntimeException(e);
                          }
                        }
    ).exceptionHandler(Throwable::printStackTrace);

    eb.<String>consumer(Event.FILE_RETURNED.toString(), message -> {
                          client.send(message.body());
                        }
    );


    return Future.succeededFuture();
  }

  private void makeFile(String fileName) throws IOException
  {
    var fs = vertx.fileSystem();

    System.out.println("fs = " + fs);

    fs.exists(fileName)
      .onComplete(S -> {
                    if (S)
                    {
                      try
                      {
                        var file = new File(fileName);
                        BufferedWriter file_writer = new BufferedWriter(new FileWriter(file));

                        file_writer.append(System.nanoTime() + "");

                        vertx.eventBus()
                             .send(Event.FILE_RETURNED.toString(),
                                   new BufferedReader(new FileReader(file)).lines().reduce("", (a, b) -> a + b)
                             );
                        return;
                      }
                      catch (IOException e)
                      {
                        throw new RuntimeException(e);
                      }
                    }
                    fs.createFile(fileName);

                    fs.writeFileBlocking(fileName, Buffer.buffer().appendString(System.nanoTime() + "_NANO_TIME"));
                    var file_cont = fs.readFile(fileName);

                    file_cont.onComplete(s -> {
                                           System.out.println(s);
                                           vertx.eventBus().send(Event.FILE_RETURNED.toString(), s + "");
                                         }, Throwable::printStackTrace
                    );

                  }, Throwable::printStackTrace
      )
    ;


  }
}
