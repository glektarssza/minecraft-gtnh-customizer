package com.glektarssza.gtnh_customizer.mixins.early.vanilla;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.glektarssza.gtnh_customizer.utils.IWorldExtensions;
import com.glektarssza.gtnh_customizer.utils.PlayerUtils;

/**
 * Mixin for the {@link World} class.
 */
@Mixin(World.class)
public abstract class WorldMixin implements IWorldExtensions {
    /**
     * A shadow of the {@code func_152379_p} method.
     *
     * @return The world render distance.
     */
    @Shadow
    protected int func_152379_p() {
        throw new UnsupportedOperationException();
    }

    /**
     * Mixin for the {@code getClosestVulnerablePlayerToEntity} method.
     *
     * @param entityIn The entity to check whether it is inside the distance.
     * @param distance The distance to check for the entity inside of.
     * @param cir The callback return information.
     */
    @Inject(method = "getClosestVulnerablePlayerToEntity", at = @At("RETURN"), cancellable = true)
    private void getClosestVulnerablePlayerToEntity$disableIfConfigured(
        final Entity entityIn,
        final double distance,
        final CallbackInfoReturnable<EntityPlayer> cir) {
        if (!(entityIn instanceof EntityLiving)) {
            return;
        }
        final EntityPlayer player = cir.getReturnValue();
        if (player == null) {
            return;
        }
        if (PlayerUtils.getIsPlayerGloballyImmune(player)) {
            cir.setReturnValue(null);
        }
    }

    /**
     * Get the render distance of the world.
     *
     * @return The render distance of the world.
     */
    @Override
    public int getRenderDistance() {
        return this.func_152379_p();
    }
}
