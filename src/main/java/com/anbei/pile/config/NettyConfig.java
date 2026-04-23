package com.anbei.pile.config;

import com.anbei.pile.codec.FrameCodec;
import com.anbei.pile.handler.FrameHandlerRegistry;
import com.anbei.pile.handler.MasterHandler;
import com.anbei.pile.handler.FrameStartValidator;
import com.anbei.pile.service.PileService;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

@Slf4j
@Configuration
public class NettyConfig {

    @Value("${netty.port:8888}")
    private int port;

    @Autowired
    private ApplicationContext context;

    private NioEventLoopGroup bossGroup;
    private NioEventLoopGroup workerGroup;
    private ChannelFuture serverChannelFuture;

    @PostConstruct
    public void start() {
        bossGroup = new NioEventLoopGroup(1);
        workerGroup = new NioEventLoopGroup();
        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .option(ChannelOption.SO_BACKLOG, 128)
                    .childOption(ChannelOption.SO_KEEPALIVE, true)
                    .childOption(ChannelOption.TCP_NODELAY, true)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast(new FrameStartValidator());
//                            ch.pipeline().addLast(new LengthFieldBasedFrameDecoder(256, 1, 1, 2, 0));
                            ch.pipeline().addLast(new MasterHandler(
                                    context.getBean(FrameCodec.class),
                                    context.getBean(FrameHandlerRegistry.class),
                                    context.getBean(PileService.class)
                            ));
                        }
                    });

            serverChannelFuture = bootstrap.bind(port).sync();
            log.info("✅ Netty server started on port {}", port);
        } catch (Exception e) {
            log.error("❌ Failed to start Netty server on port {}", port, e);
            shutdown();
        }
    }

    @PreDestroy
    public void shutdown() {
        log.info("Shutting down Netty server...");
        try {
            if (serverChannelFuture != null) {
                serverChannelFuture.channel().close().sync();
            }
        } catch (InterruptedException e) {
            log.error("Error closing server channel", e);
            Thread.currentThread().interrupt();
        } finally {
            if (bossGroup != null) {
                bossGroup.shutdownGracefully();
            }
            if (workerGroup != null) {
                workerGroup.shutdownGracefully();
            }
            log.info("Netty server shutdown complete");
        }
    }
}