package com.glektarssza.gtnh_customizer.mixins.early.vanilla;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.glektarssza.gtnh_customizer.utils.PlayerUtils;

/**
 * Mixin for the {@code EntityAITarget} class.
 */
@Mixin(EntityAITarget.class)
public class EntityAITargetMixin {
    /**
     * Mixin for the {@code isSuitableTarget} method.
     *
     * @param target The target to check for validity.
     * @param includeInvincibles Whether to include invincible targets.
     * @param cir The callback return information.
     */
    @Inject(method = "isSuitableTarget", at = @At("RETURN"), cancellable = true)
    private void isSuitableTarget$disableIfConfigured(
        final EntityLivingBase target,
        final boolean includeInvincibles,
        final CallbackInfoReturnable<Boolean> cir) {
        if (!(target instanceof final EntityPlayer player)) {
            return;
        }
        if (PlayerUtils.getIsPlayerGloballyImmune(player)) {
            cir.setReturnValue(false);
        }
    }
}
