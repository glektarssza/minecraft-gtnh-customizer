package com.glektarssza.gtnh_customizer.mixins.early.vanilla;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.URI;
import java.util.Iterator;
import java.util.List;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.minecraft.network.NetworkManager;
import net.minecraft.util.MessageDeserializer;
import net.minecraft.util.MessageDeserializer2;
import net.minecraft.util.MessageSerializer;
import net.minecraft.util.MessageSerializer2;

import org.spongepowered.asm.mixin.Mixin;

import com.glektarssza.gtnh_customizer.GTNHCustomizer;
import com.glektarssza.gtnh_customizer.api.v2.annotation.NotNull;
import com.glektarssza.gtnh_customizer.config.Config;
import com.glektarssza.gtnh_customizer.networking.SOCKSv5Handler;
import com.glektarssza.gtnh_customizer.utils.TypeHelpers;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.util.concurrent.Promise;

/**
 * A mixin to the {@link NetworkManager} class.
 */
@Mixin(NetworkManager.class)
public abstract class NetworkManagerMixin {
    /**
     * A wrapper around the
     * {@link NetworkManager#provideLanClient(InetAddress, int)
     * provideLanClient} method.
     *
     * @param address The address to connect to.
     * @param port The port to connect to.
     * @param original The original operation for calling if required.
     *
     * @return The new {@link NetworkManager} instance.
     */
    // NOTE: expect = 0 because this is a client-only method and will not exist
    // -- on servers!
    @WrapMethod(method = "provideLanClient(Ljava/net/InetAddress;I)Lnet/minecraft/network/NetworkManager;", expect = 0)
    private static NetworkManager wrapProvideLanClientWithProxySupport(
        final InetAddress address, final int port,
        final Operation<NetworkManager> original) {
        GTNHCustomizer.getLogger()
            .debug("Entering NetworkManager#provideLanClient wrapper...");
        if (!Config.getProxySupportEnabled()) {
            GTNHCustomizer.getLogger()
                .debug("Proxy support not enabled, bypassing logic!");
            return original.call(address, port);
        }
        try {
            final URI uri = URI
                .create("socket://" + address.getHostAddress() + ":"
                    + Integer.toString(port));
            GTNHCustomizer.getLogger()
                .debug("Attempting to fetch default proxy selector...");
            final ProxySelector ps = ProxySelector.getDefault();
            final List<Proxy> proxies = ps.select(uri);
            GTNHCustomizer.getLogger()
                .debug(
                    "Got {} possible proxies, attempting proxied connection!",
                    proxies.size());
            final Iterator<Proxy> it = proxies.iterator();
            while (it.hasNext()) {
                final Proxy p = it.next();
                if (p == Proxy.NO_PROXY) {
                    return original.call(address, port);
                } else if (p
                    .address() instanceof final InetSocketAddress proxySocketAddress) {
                    final NetworkManager networkManager = new NetworkManager(
                        true);
                    final Promise<Channel> socksPromise = NetworkManager.eventLoops
                        .next().<Channel>newPromise();
                    final Bootstrap bootstrap = new Bootstrap();
                    bootstrap.group(NetworkManager.eventLoops);
                    GTNHCustomizer.getLogger()
                        .debug(
                            "Attempting proxied connection via \"{}\" to \"{}\"...",
                            p, uri);
                    @NotNull
                    final String proxyHostAddress = proxySocketAddress
                        .getHostString();
                    final Short proxyHostPort = (short) proxySocketAddress
                        .getPort();
                    @NotNull
                    final String targetHostAddress = TypeHelpers
                        .castToNonNull(address.toString()
                            .split("/")[0].isEmpty()
                                ? address.toString().split("/")[1]
                                : address.toString().split("/")[0]);
                    bootstrap
                        .handler(new ChannelInitializer<NioSocketChannel>() {
                            @Override
                            protected void initChannel(
                                final NioSocketChannel channel)
                                throws Exception {
                                try {
                                    channel.config().setOption(
                                        ChannelOption.IP_TOS,
                                        Integer.valueOf(24));
                                } catch (final ChannelException _) {
                                    // -- Does nothing
                                }

                                try {
                                    channel.config().setOption(
                                        ChannelOption.TCP_NODELAY,
                                        Boolean.valueOf(false));
                                } catch (final ChannelException _) {
                                    // -- Does nothing
                                }
                                channel.pipeline().addFirst("socks_connector",
                                    new SOCKSv5Handler(proxyHostAddress,
                                        proxyHostPort, targetHostAddress,
                                        (short) port, socksPromise));
                            }
                        });
                    try {
                        bootstrap.channel(NioSocketChannel.class)
                            .connect(proxySocketAddress).syncUninterruptibly();
                        socksPromise.awaitUninterruptibly();
                        final Channel channel = socksPromise.getNow();
                        if (!socksPromise.isSuccess()) {
                            throw new RuntimeException(
                                "Failed to connect to SOCKSv5 proxy",
                                socksPromise.cause());
                        }
                        channel.pipeline()
                            .addLast("timeout",
                                new ReadTimeoutHandler(20))
                            .addLast("splitter",
                                new MessageDeserializer2())
                            .addLast("decoder",
                                new MessageDeserializer(
                                    NetworkManager.field_152462_h))
                            .addLast("prepender",
                                new MessageSerializer2())
                            .addLast("encoder",
                                new MessageSerializer(
                                    NetworkManager.field_152462_h))
                            .addLast("packet_handler",
                                networkManager)
                            // -- Signal again that the channel is active to
                            // -- Minecraft's networking logic
                            .fireChannelActive();
                        GTNHCustomizer.getLogger()
                            .debug(
                                "Established a connection via proxy! Proceeding!");
                        return networkManager;
                    } catch (final Throwable t) {
                        GTNHCustomizer.getLogger()
                            .debug(
                                "Failed to establish a connection via proxy, continuing to next proxy!",
                                t);
                        if (t instanceof final IOException ioe) {
                            ps.connectFailed(uri, p.address(), ioe);
                        }
                    }
                } else {
                    GTNHCustomizer.getLogger()
                        .warn(
                            "Unsupported proxy type, continuing to next proxy!");
                    continue;
                }
            }
            GTNHCustomizer.getLogger()
                .debug(
                    "All proxies failed, falling back to Minecraft's logic!");
            // -- If none of our proxies work, just call the original method
            return original.call(address, port);
        } catch (final Throwable t) {
            GTNHCustomizer.getLogger()
                .warn(
                    "Fatal unhandled exception in proxy support mixin while attempting server connection, falling back to Minecraft's original code!");
            GTNHCustomizer.getLogger()
                .warn(t);
            // -- Any unhandled exceptions, just call the original method
            return original.call(address, port);
        }
    }
}
