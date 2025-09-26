
package io.vertx.starter.practicles.project3.fileServer;

import java.net.InetSocketAddress;

import io.vertx.core.net.SocketAddress;

class Const
{

  public static final SocketAddress SERVER_ADDR = SocketAddress.inetSocketAddress(new InetSocketAddress("localhost",
                                                                                                        9090));

}

