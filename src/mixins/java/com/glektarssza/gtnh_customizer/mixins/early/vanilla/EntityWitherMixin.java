package com.glektarssza.gtnh_customizer.mixins.early.vanilla;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.glektarssza.gtnh_customizer.utils.PlayerUtils;

/**
 * Mixin for the {@code EntityWither} class.
 */
@Mixin(EntityWither.class)
public class EntityWitherMixin {
    /**
     * Mixin for the {@code attackEntityWithRangedAttack} method.
     *
     * @param target The target to attack.
     * @param p_82196_2_ The amount of damage to do to the target.
     * @param ci The callback information.
     */
    @Inject(method = "attackEntityWithRangedAttack", at = @At("TAIL"), cancellable = true)
    private void attackEntityWithRangedAttack$disableIfConfigured(
        final EntityLivingBase target,
        final float p_82196_2_, final CallbackInfo ci) {
        if (!(target instanceof final EntityPlayer player)) {
            return;
        }
        if (PlayerUtils.getIsPlayerGloballyImmune(player)) {
            ci.cancel();
        }
    }
}
