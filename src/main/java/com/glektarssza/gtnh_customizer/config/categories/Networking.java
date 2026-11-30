package com.glektarssza.gtnh_customizer.config.categories;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property.Type;

import com.glektarssza.gtnh_customizer.api.v2.annotation.NotNull;
import com.glektarssza.gtnh_customizer.config.Category;
import com.glektarssza.gtnh_customizer.config.Config;
import com.glektarssza.gtnh_customizer.config.Property;

/**
 * The networking-related configuration category.
 */
public class Networking extends Category {

    @NotNull
    public final Property<Boolean> proxySupportEnabled;

    /**
     * Create a new instance.
     */
    public Networking() {
        this.proxySupportEnabled = new Property<Boolean>(this) {
            @Override
            @NotNull
            public String getID() {
                return "proxy_support_enabled";
            }

            @Override
            @NotNull
            public Type getValueType() {
                return Type.BOOLEAN;
            }

            @Override
            @NotNull
            public Boolean getDefaultValue() {
                return true;
            }

            @Override
            public boolean getRequiresWorldRestart() {
                return true;
            }

            @Override
            public void loadValue(final Configuration config) {
                Config.setProxySupportEnabled(
                    config.getCategory(this.getParent().getFullPath())
                        .get(this.getID()).getBoolean());
            }

            @Override
            public void saveValue(final Configuration config) {
                config.getCategory(this.getParent().getFullPath())
                    .get(this.getID())
                    .set(Config.getProxySupportEnabled());
            }
        };
        this.childProperties.add(this.proxySupportEnabled);
    }

    @Override
    @NotNull
    public String getID() {
        return "networking";
    }

    @Override
    public boolean getRequiresWorldRestart() {
        return false;
    }

    @Override
    public boolean getRequiresGameRestart() {
        return false;
    }
}
