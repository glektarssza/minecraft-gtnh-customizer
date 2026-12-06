package com.glektarssza.gtnh_customizer.mixins.early.vanilla;

import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.glektarssza.gtnh_customizer.utils.PlayerUtils;

/**
 * A mixin to the {@link EntityPigZombie} class.
 */
@Mixin(EntityPigZombie.class)
public class EntityPigZombieMixin {
    /**
     * Mixin for the {@code findPlayerToAttack} method.
     *
     * @param cir The callback return information.
     */
    @Inject(method = "findPlayerToAttack", at = @At("RETURN"), cancellable = true)
    public void findPlayerToAttack(final CallbackInfoReturnable<Entity> cir) {
        final Entity target = cir.getReturnValue();
        if (target == null) {
            return;
        }
        if (!(target instanceof final EntityPlayer player)) {
            return;
        }
        if (PlayerUtils.getIsPlayerGloballyImmune(player)) {
            cir.setReturnValue(null);
        }
    }

    /**
     * Mixin for the {@code becomeAngryAt} method.
     *
     * @param target The target to become angry at.
     * @param ci The callback information.
     */
    @Inject(method = "becomeAngryAt", at = @At("HEAD"), cancellable = true)
    public void becomeAngryAt$disableIfConfigured(final Entity target,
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
