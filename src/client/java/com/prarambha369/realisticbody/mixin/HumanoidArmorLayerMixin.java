package com.prarambha369.realisticbody.mixin;

import com.prarambha369.realisticbody.RealisticBodyClient;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HumanoidArmorLayer.class)
abstract class HumanoidArmorLayerMixin<S extends HumanoidRenderState, A extends HumanoidModel<S>> {
    @Inject(method = "getArmorModel", at = @At("RETURN"))
    private void realisticbody$scaleArmor(S state, EquipmentSlot slot, CallbackInfoReturnable<A> cir) {
        if (state instanceof AvatarRenderState avatarState) {
            RealisticBodyClient.applyBody(cir.getReturnValue(), avatarState.id);
        }
    }
}
