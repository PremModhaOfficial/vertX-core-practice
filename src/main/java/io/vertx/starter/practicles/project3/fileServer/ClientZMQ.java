package io.vertx.starter.practicles.project3.fileServer;

import static io.vertx.starter.practicles.project3.fileServer.Const.CLIENT_ADDR;

import java.util.Scanner;

import org.zeromq.SocketType;
import org.zeromq.ZContext;
import org.zeromq.ZMsg;

public class ClientZMQ
{
  private static final Scanner sc = new Scanner(System.in);

  public static void main(String[] args)
  {
    try (var ctx = new ZContext())
    {
      var server = ctx.createSocket(SocketType.REQ);
      server.setIdentity("CLIENT:%s".formatted(System.nanoTime()).getBytes());
      server.connect(CLIENT_ADDR);

      while (!Thread.currentThread().isInterrupted())
      {
        var msg = new ZMsg();
        System.out.println("Enter filename");
        msg.add(sc.nextLine().trim());

        msg.send(server);
        msg.clear();
        msg = null;

        var resp = server.recvStr();

        System.out.println(resp);
      }

    }
  }

}
