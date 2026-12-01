package com.glektarssza.gtnh_customizer.mixins.early.vanilla;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.glektarssza.gtnh_customizer.utils.PlayerUtils;

/**
 * Mixin for the {@code EntityDragon} class.
 */
@Mixin(EntityDragon.class)
public class EntityDragonMixin {
    /**
     * The distance from which the dragon attacks from.
     */
    private static final float ATTACK_DISTANCE = 10.0f;

    /**
     * A shadow of the {@code target} field.
     */
    @Shadow
    private Entity target;

    /**
     * Mixin for the {@code attackEntitiesInList} method.
     *
     * @param targetEntities The entities being targeted.
     * @param ci The callback information.
     */
    @SuppressWarnings("rawtypes")
    @Inject(method = "attackEntitiesInList", at = @At("HEAD"), cancellable = true)
    private void attackEntitiesInList$disableIfConfigured(
        final List targetEntities,
        final CallbackInfo ci) {
        final EntityDragon self = (EntityDragon) (Object) this;
        for (int i = 0; i < targetEntities.size(); ++i) {
            final Entity targetEntity = (Entity) targetEntities.get(i);
            EntityPlayer player = null;
            if (targetEntity instanceof EntityLivingBase) {
                if (targetEntity instanceof EntityPlayer) {
                    player = (EntityPlayer) targetEntity;
                }
                if (player != null) {
                    if (PlayerUtils.getIsPlayerGloballyImmune(player)) {
                        continue;
                    }
                }
                targetEntity.attackEntityFrom(DamageSource.causeMobDamage(self),
                    EntityDragonMixin.ATTACK_DISTANCE);
            }
        }
        ci.cancel();
    }

    /**
     * Mixin for the {@code setNewTarget} method.
     *
     * @param ci The callback information.
     */
    @Inject(method = "setNewTarget", at = @At("TAIL"), cancellable = true)
    private void setNewTarget$disableIfConfigured(final CallbackInfo ci) {
        EntityPlayer player = null;
        if (this.target instanceof EntityPlayer) {
            player = (EntityPlayer) this.target;
        }
        if (player == null) {
            return;
        }
        if (PlayerUtils.getIsPlayerGloballyImmune(player)) {
            this.target = null;
        }
    }
}
