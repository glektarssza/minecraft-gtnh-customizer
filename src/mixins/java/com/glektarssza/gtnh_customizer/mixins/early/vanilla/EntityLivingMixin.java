package com.glektarssza.gtnh_customizer.mixins.early.vanilla;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.glektarssza.gtnh_customizer.utils.PlayerUtils;

/**
 * Mixin for the {@link EntityLiving} class.
 */
@Mixin(EntityLiving.class)
public class EntityLivingMixin {
    /**
     * Mixin for the {@link EntityLiving#setAttackTarget} method.
     *
     * @param target The target to set the attack target to.
     * @param ci The callback information.
     */
    @Inject(method = "setAttackTarget", at = @At(value = "HEAD"), cancellable = true)
    public void setAttackTarget$disableIfConfigured(
        final EntityLivingBase target,
        final CallbackInfo ci) {
        if (target == null) {
            return;
        }
        if (!(target instanceof final EntityPlayer player)) {
            return;
        }
        if (PlayerUtils.getIsPlayerGloballyImmune(player)) {
            ci.cancel();
        }
    }
}
