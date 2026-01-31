package com.Liam.netty;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;

public class AppServer  {
    private int port;

    public AppServer(int port){
        this.port = port;
    }

    public void start(){
        //boss only responsible for handle the requests and dispatch the these to worker
        NioEventLoopGroup bosses = new NioEventLoopGroup(2);
        NioEventLoopGroup workers = new NioEventLoopGroup(10);

        try {
            //need a server guide the program
            ServerBootstrap serverBootstrap = new ServerBootstrap();
            serverBootstrap
                    .group(bosses, workers)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                                      @Override
                                      protected void initChannel(SocketChannel socketChannel) throws Exception {
                                          socketChannel.pipeline().addLast(new ChannelHandlerHelloServer() {
                                          });
                                      }
                                  });
            //bind a port
            ChannelFuture future = serverBootstrap.bind(port).sync();

            System.out.println("Netty server started on port " + port);

            future.channel().closeFuture().sync();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            bosses.shutdownGracefully();
            workers.shutdownGracefully();
        }

    }

    public static void main(String[] args) {
        new AppServer(8080).start();
    }

}
