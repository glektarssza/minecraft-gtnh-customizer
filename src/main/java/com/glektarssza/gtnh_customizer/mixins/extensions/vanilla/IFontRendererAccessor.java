package com.glektarssza.gtnh_customizer.mixins.extensions.vanilla;

import net.minecraft.client.gui.FontRenderer;

import com.glektarssza.gtnh_customizer.api.v2.exception.InvalidStateException;

/**
 * An interface for objects that provide access to a {@link FontRenderer}.
 */
public interface IFontRendererAccessor {
    /**
     * Get the {@link FontRenderer} this instance provides.
     *
     * @return The {@link FontRenderer} this instance provides.
     */
    default FontRenderer getFontRenderer() {
        throw new InvalidStateException("Should never be in this state!");
    }
}
