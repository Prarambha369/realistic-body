package com.prarambha369.realisticbody.mixin;

import com.prarambha369.realisticbody.RealisticBody;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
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
        RealisticBody.onPlayerDamage(player, source, amount);
    }

    @Inject(method = "completeUsingItem", at = @At("HEAD"))
    private void realisticbody$recordFood(CallbackInfo ci) {
        LivingEntity entity = (LivingEntity)(Object)this;
        if (!(entity instanceof ServerPlayer player)) return;
        FoodProperties food = player.getUseItem().get(DataComponents.FOOD);
        if (food != null) RealisticBody.onPlayerEat(player, food);
    }
}
