
package io.vertx.starter.practicles.project3;

import java.net.InetSocketAddress;

import io.vertx.core.net.SocketAddress;

public class Const
{

  public static final SocketAddress ADDRESS = SocketAddress.inetSocketAddress(new InetSocketAddress("localhost", 9090));


  public static final String CLIENT_REQUESTED_FILE = "client_requested_file";

}
