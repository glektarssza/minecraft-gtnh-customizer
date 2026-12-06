package com.glektarssza.gtnh_customizer.mixins.extensions.vanilla;

import net.minecraft.client.gui.GuiTextField;

import com.glektarssza.gtnh_customizer.api.v2.exception.InvalidStateException;

/**
 * An interface to provide access to some internals of a {@link GuiTextField}
 */
public interface IGuiTextFieldAccessor extends IFontRendererAccessor {
    /**
     * Get whether background drawing is enabled.
     *
     * @return Whether background drawing is enabled.
     */
    default boolean isBackgroundDrawingEnabled() {
        throw new InvalidStateException("Should never be in this state!");
    }
}
