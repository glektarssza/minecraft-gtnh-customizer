package com.glektarssza.gtnh_customizer.api.config;

import java.nio.file.Path;

import com.glektarssza.gtnh_customizer.api.v2.annotation.NotNull;
import com.glektarssza.gtnh_customizer.api.v2.annotation.Nullable;

/**
 * An interface defining the shape of a mod configuration.
 */
public interface IModConfig {
    /**
     * Get the name of the mod this instance represents a configuration for.
     *
     * @return The name of the mod this instance represents a configuration for.
     */
    @NotNull
    String getModName();

    /**
     * Get the path to the root Minecraft mod configuration directory.
     *
     * @return The path to the root Minecraft mod configuration directory.
     */
    @NotNull
    Path getRootMCConfigPath();

    /**
     * Get the path to the root configuration directory for this mod.
     *
     * @apiNote This method may return {@code null} if this mod's configuration
     *          lives inside the root Minecraft mod configuration directory.
     *
     * @return The path to the root configuration directory for this mod or
     *         {@code null} if the mod's configuration lives inside the root
     *         Minecraft mod configuration directory.
     */
    @Nullable
    Path getRootModConfigPath();

    /**
     * Get the path to the configuration sub-directory for this configuration.
     *
     * @apiNote This method may return {@code null} if this configuration lives
     *          inside the root mod configuration directory.
     *
     * @return The path to the configuration sub-directory for this
     *         configuration or {@code null} if the configuration lives inside
     *         the root mod configuration directory.
     */
    @Nullable
    Path getModConfigSubPath();

    /**
     * Get the full path to the file that stores this configuration.
     *
     * @return The full path to the file that stores this configuration.
     */
    @NotNull
    default Path getFullConfigPath() {
        final Path modRootPath = this.getRootModConfigPath();
        final Path modSubPath = this.getModConfigSubPath();
        final String modName = this.getModName();
        Path result = this.getRootMCConfigPath();
        if (modRootPath != null) {
            result = result.resolve(modRootPath);
        }
        if (modSubPath != null) {
            result = result.resolve(modSubPath);
        }
        result = result.resolve(modName + ".json");
        if (result != null) {
            return result;

        }
        throw new NullPointerException(
            "Failed to calculate full mod configuration file path");
    }
}
