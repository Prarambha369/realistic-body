package com.prarambha369.realisticbody.mixin;

import com.prarambha369.realisticbody.BodyState;
import com.prarambha369.realisticbody.RealisticBody;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityDamageMixin {
    @Inject(method = "hurtServer", at = @At("TAIL"))
    private void realisticbody$applyDamage(ServerLevel level, DamageSource source, float amount,
                                           CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) return;
        LivingEntity entity = (LivingEntity)(Object)this;
        if (!(entity instanceof ServerPlayer player)) return;
        boolean fall = source.is(net.minecraft.tags.DamageTypeTags.IS_FALL);
        boolean explosion = source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION);
        BodyState.Part part = BodyState.damagePart(explosion, fall,
                player.position(), player.getY(), player.getBbHeight());
        RealisticBody.damage(player, part, amount * 18.0f);
    }
}
