package com.prarambha369.realisticbody.mixin;

import com.prarambha369.realisticbody.RealisticBodyClient;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerModel.class)
public abstract class PlayerModelMixin {
    @Inject(method = "createMesh", at = @At("RETURN"))
    private static void realisticbody$addBodyShape(CubeDeformation deformation, boolean slim,
                                                    CallbackInfoReturnable<MeshDefinition> cir) {
        var body = cir.getReturnValue().getRoot().getChild("body");
        body.addOrReplaceChild("realisticbody_belly",
                CubeListBuilder.create().texOffs(16, 16)
                        .addBox(-3.0f, -2.0f, -3.0f, 6.0f, 3.0f, 3.0f,
                                new CubeDeformation(0.15f))
                        .texOffs(16, 16)
                        .addBox(-4.0f, 1.0f, -4.0f, 8.0f, 5.0f, 4.0f,
                                new CubeDeformation(0.35f)),
                PartPose.offset(0.0f, 6.0f, -1.0f));
        body.getChild("jacket").addOrReplaceChild("realisticbody_belly",
                CubeListBuilder.create().texOffs(16, 32)
                        .addBox(-3.0f, -2.0f, -3.0f, 6.0f, 3.0f, 3.0f,
                                new CubeDeformation(0.35f))
                        .texOffs(16, 32)
                        .addBox(-4.0f, 1.0f, -4.0f, 8.0f, 5.0f, 4.0f,
                                new CubeDeformation(0.55f)),
                PartPose.offset(0.0f, 6.0f, -1.0f));
    }

    @Inject(method = "createArmorMeshSet", at = @At("RETURN"))
    private static void realisticbody$addChestplateBelly(CubeDeformation inner, CubeDeformation outer,
            CallbackInfoReturnable<ArmorModelSet<MeshDefinition>> cir) {
        // Sits just outside the jacket belly and uses the solid rows of the chestplate texture.
        cir.getReturnValue().chest().getRoot().getChild("body").addOrReplaceChild("realisticbody_belly",
                CubeListBuilder.create().texOffs(18, 21)
                        .addBox(-3.0f, -2.0f, -3.0f, 6.0f, 3.0f, 3.0f,
                                new CubeDeformation(0.75f))
                        .texOffs(16, 20)
                        .addBox(-4.0f, 1.0f, -4.0f, 8.0f, 5.0f, 4.0f,
                                new CubeDeformation(0.95f)),
                PartPose.offset(0.0f, 6.0f, -1.0f));
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V",
            at = @At("TAIL"))
    private void realisticbody$applyBody(AvatarRenderState state, CallbackInfo ci) {
        RealisticBodyClient.applyBody((PlayerModel)(Object)this, state.id);
    }
}
