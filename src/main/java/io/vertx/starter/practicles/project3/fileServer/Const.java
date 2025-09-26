
package io.vertx.starter.practicles.project3.fileServer;

class Const
{

  private static final int PORT = 9090;
  public static final String SERVER_ADDR = "tcp://*:" + PORT;
  public static final String CLIENT_ADDR = "tcp://localhost:" + PORT;


}

enum Event
{
  FILE_REQUESTED,
  FILE_RETURNED;
}

