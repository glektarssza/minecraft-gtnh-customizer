package com.glektarssza.gtnh_customizer.mixins.early.vanilla;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.glektarssza.gtnh_customizer.utils.PlayerUtils;

/**
 * Mixin for the {@link EntityCreature} class.
 */
@Mixin(EntityCreature.class)
public class EntityCreatureMixin {
    /**
     * A shadow of the {@code entityToAttack} field.
     */
    @Shadow
    private Entity entityToAttack;

    /**
     * Mixin for the {@link EntityCreature#setTarget} method.
     *
     * @param target The target to set.
     * @param ci The callback return information.
     */
    @Inject(method = "setTarget", at = @At(value = "HEAD"), cancellable = true)
    public void overrideSetTarget(final Entity target, final CallbackInfo ci) {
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

    /**
     * Mixin for the {@link EntityCreature#updateEntityActionState} method.
     *
     * @param ci The callback information.
     */
    @Inject(method = "updateEntityActionState", at = @At(value = "INVOKE_ASSIGN", target = "net.minecraft.entity.EntityCreature.findPlayerToAttack()Lnet/minecraft/entity/Entity;"))
    public void updateEntityActionState$disableIfConfigured(
        final CallbackInfo ci) {
        final Entity target = this.entityToAttack;
        if (target == null) {
            return;
        }
        if (!(target instanceof final EntityPlayer player)) {
            return;
        }
        if (PlayerUtils.getIsPlayerGloballyImmune(player)) {
            this.entityToAttack = null;
        }
    }
}
