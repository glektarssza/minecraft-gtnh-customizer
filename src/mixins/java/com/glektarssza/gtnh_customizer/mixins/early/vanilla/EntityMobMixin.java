package com.glektarssza.gtnh_customizer.mixins.early.vanilla;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.glektarssza.gtnh_customizer.utils.PlayerUtils;

/**
 * Mixin for the {@link EntityMob} class.
 */
@Mixin(EntityMob.class)
public class EntityMobMixin {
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
     * Mixin for the {@code attackEntityFrom} method.
     *
     * @param damageSource The source of the damage.
     * @param amount The amount of damage being done.
     * @param cir The callback return information.
     */
    @Inject(method = "attackEntityFrom", at = @At("RETURN"), cancellable = true)
    public void attackEntityFrom$disableIfConfigured(
        final DamageSource damageSource,
        final float amount,
        final CallbackInfoReturnable<Boolean> cir) {
        final EntityMob self = (EntityMob) (Object) this;
        final Entity targetEntity = self.getEntityToAttack();
        if (targetEntity == null) {
            return;
        }
        if (!(targetEntity instanceof final EntityLivingBase target)) {
            return;
        }
        if (!(target instanceof final EntityPlayer player)) {
            return;
        }
        if (PlayerUtils.getIsPlayerGloballyImmune(player)) {
            self.setTarget(null);
        }
    }
}
