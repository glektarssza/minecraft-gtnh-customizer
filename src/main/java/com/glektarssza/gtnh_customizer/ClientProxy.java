package com.glektarssza.gtnh_customizer;

import java.net.ProxySelector;

import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.relauncher.Side;

import com.glektarssza.gtnh_customizer.api.v2.annotation.NotNull;
import com.glektarssza.gtnh_customizer.config.Config;
import com.glektarssza.gtnh_customizer.event.ProxyConfigChangedEvent;
import com.glektarssza.gtnh_customizer.networking.JVMPropertyProxySelector;

/**
 * The client-side proxy.
 */
public class ClientProxy extends CommonProxy {
    /**
     * Get the Minecraft world.
     *
     * @return The Minecraft world.
     */
    @Override
    public World getWorld() {
        return Minecraft.getMinecraft().theWorld;
    }

    /**
     * Get the side the mod is running on.
     *
     * @return The side the mod is running on.
     */
    @NotNull
    @Override
    public Side getSide() {
        return Side.CLIENT;
    }

    /**
     * Get the currently configured view distance, in chunks.
     *
     * @return The currently configured view distance, in chunks.
     */
    @Override
    public int getViewDistanceChunks() {
        return Minecraft.getMinecraft().gameSettings.renderDistanceChunks;
    }

    @Override
    public void preInit(final FMLPreInitializationEvent event) {
        super.preInit(event);
        this.getLogger().info("Pre-initializing client-side for {}...",
            Tags.MOD_NAME);
        this.getLogger().info("Registering global proxy selector...",
            Tags.MOD_NAME);
        if (Config.getProxySupportEnabled()) {
            try {
                ProxySelector.setDefault(
                    new JVMPropertyProxySelector("socksProxyHost",
                        "socksProxyPort"));
            } catch (final Throwable t) {
                this.getLogger()
                    .warn("Failed to register global proxy selector!");
                this.getLogger()
                    .warn(t);
            }
        }
        this.getLogger().info("Done pre-initializing client-side for {}!",
            Tags.MOD_NAME);
    }

    /**
     * Handle the mod initialization event.
     *
     * @param event The incoming event.
     */
    @Override
    public void init(final FMLInitializationEvent event) {
        super.init(event);
        this.getLogger().info("Initializing client-side for {}...",
            Tags.MOD_NAME);
        this.getLogger().info("Registering key bindings for {}...",
            Tags.MOD_NAME);
        KeyBindings.registerKeybinds();
        this.getLogger().info("Done initializing client-side for {}!",
            Tags.MOD_NAME);
    }

    @Override
    public void proxyConfigChanged(final ProxyConfigChangedEvent event) {
        if (event.newSetting) {
            try {
                ProxySelector.setDefault(
                    new JVMPropertyProxySelector("socksProxyHost",
                        "socksProxyPort"));
            } catch (final Throwable t) {
                this.getLogger()
                    .warn("Failed to register global proxy selector!");
                this.getLogger()
                    .warn(t);
            }
        } else {
            try {
                ProxySelector.setDefault(null);
            } catch (final Throwable t) {
                this.getLogger()
                    .warn("Failed to unregister global proxy selector!");
                this.getLogger()
                    .warn(t);
            }
        }
    }
}
