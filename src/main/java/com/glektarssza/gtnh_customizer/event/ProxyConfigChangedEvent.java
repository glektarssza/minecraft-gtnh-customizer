package com.glektarssza.gtnh_customizer.event;

import cpw.mods.fml.common.eventhandler.Event;

/**
 * An event that is fired when the proxy support enabled setting changes.
 */
public class ProxyConfigChangedEvent extends Event {
    /**
     * The new setting value.
     */
    public final boolean newSetting;

    /**
     * Create a new instance.
     *
     * @param aNewSetting The new setting value.
     */
    public ProxyConfigChangedEvent(final boolean aNewSetting) {
        this.newSetting = aNewSetting;
    }
}
