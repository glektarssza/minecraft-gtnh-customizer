package com.glektarssza.gtnh_customizer.mixins.early.vanilla;

import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.glektarssza.gtnh_customizer.config.Config;
import com.glektarssza.gtnh_customizer.utils.PlayerUtils;

/**
 * Mixin for the {@code EntityEnderman} class.
 */
@Mixin(EntityEnderman.class)
public class EntityEndermanMixin {
    /**
     * Mixin for the {@code findPlayerToAttack} method.
     *
     * @param cir The callback return information.
     */
    @Inject(method = "findPlayerToAttack", at = @At("RETURN"), cancellable = true)
    public void findPlayerToAttack$disableIfConfigured(
        final CallbackInfoReturnable<Entity> cir) {
        final Entity returnValue = cir.getReturnValue();
        EntityPlayer player = null;
        if (returnValue instanceof EntityPlayer) {
            player = (EntityPlayer) returnValue;
        }
        if (player == null) {
            return;
        }
        if (PlayerUtils.getIsPlayerGloballyImmune(player)) {
            cir.setReturnValue(null);
        }
    }

    /**
     * Mixin for the {@code shouldAttackPlayer} method.
     *
     * @param player The player to check whether we should attack.
     * @param cir The callback return information.
     */
    @Inject(method = "shouldAttackPlayer", at = @At("RETURN"), cancellable = true)
    public void shouldAttackPlayer$disableIfConfigured(
        final EntityPlayer player,
        final CallbackInfoReturnable<Boolean> cir) {
        if (player == null) {
            return;
        }
        if (PlayerUtils.getIsPlayerGloballyImmune(player)) {
            cir.setReturnValue(false);
        }
    }

    /**
     * Mixin for the {@code teleportTo} method.
     *
     * @param x The X coordinate to teleport to.
     * @param y The Y coordinate to teleport to.
     * @param z The Z coordinate to teleport to.
     * @param cir The callback return information.
     */
    @Inject(method = "teleportTo", at = @At("HEAD"), cancellable = true)
    public void teleportTo$disableIfConfigured(final double x, final double y,
        final double z,
        final CallbackInfoReturnable<Boolean> cir) {
        if (Config.getPreventEnderMobTeleportation()) {
            cir.setReturnValue(false);
        }
    }
}
