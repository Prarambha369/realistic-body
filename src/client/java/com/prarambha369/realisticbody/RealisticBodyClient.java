package com.prarambha369.realisticbody;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.resources.Identifier;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.gui.screens.ChatScreen;

import java.util.Map;
import java.util.WeakHashMap;

public final class RealisticBodyClient implements ClientModInitializer {
    private static final Map<Integer, BodyPayload> STATES = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<ModelPart, Float> BRUISES = new WeakHashMap<>();
    private static boolean visible = RealisticBody.CONFIG.hudEnabled;
    private static volatile float previewModelYaw;
    private static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.realisticbody.toggle",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_H,
                KeyMapping.Category.register(Identifier.parse(RealisticBody.MOD_ID + ":category"))));

        ClientPlayNetworking.registerGlobalReceiver(BodyPayload.TYPE, (payload, context) -> {
            STATES.put(payload.entityId(), payload);
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> STATES.clear());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) visible = !visible;
        });

        HudElementRegistry.addLast(Identifier.parse(RealisticBody.MOD_ID + ":hud"), graphics -> {
            Minecraft minecraft = Minecraft.getInstance();
            if (!visible || minecraft.player == null || minecraft.gui.hud.isHidden()
                    || minecraft.gui.screen() instanceof ChatScreen) return;
            BodyPayload payload = STATES.get(minecraft.player.getId());
            if (payload == null) return;

            int x = 8;
            int y = 8;
            graphics.fill(x - 4, y - 4, x + 132, y + 119, 0xD014181E);
            graphics.text(minecraft.font, "BODY", x + 6, y + 2, 0xFFFFFFFF, false);
            graphics.fill(x + 5, y + 14, x + 126, y + 15, 0xFF555D68);

            drawRow(graphics, minecraft, x, y + 19, "Head",
                    payload.parts().getOrDefault(BodyState.Part.HEAD, 100.0f), 0);
            drawRow(graphics, minecraft, x, y + 31, "Torso",
                    payload.parts().getOrDefault(BodyState.Part.TORSO, 100.0f), 0);
            drawRow(graphics, minecraft, x, y + 43, "L Arm",
                    payload.parts().getOrDefault(BodyState.Part.LEFT_ARM, 100.0f), 0);
            drawRow(graphics, minecraft, x, y + 55, "R Arm",
                    payload.parts().getOrDefault(BodyState.Part.RIGHT_ARM, 100.0f), 0);
            drawRow(graphics, minecraft, x, y + 67, "L Leg",
                    payload.parts().getOrDefault(BodyState.Part.LEFT_LEG, 100.0f), 0);
            drawRow(graphics, minecraft, x, y + 79, "R Leg",
                    payload.parts().getOrDefault(BodyState.Part.RIGHT_LEG, 100.0f), 0);
            drawRow(graphics, minecraft, x, y + 91, "Fat", payload.fat(), 1);
            drawRow(graphics, minecraft, x, y + 103, "Muscle", payload.muscle(), 2);
        });
    }

    private static void drawRow(GuiGraphicsExtractor graphics, Minecraft minecraft, int x, int y,
                                String label, float value, int type) {
        int shown = Math.round(value);
        double progress = type == 0 ? Math.max(0.0, Math.min(1.0, value / 100.0))
                : Math.max(0.0, Math.min(1.0, (value + 100.0) / 200.0));
        int color = type == 1 ? 0xFF69B8E8 : type == 2 ? 0xFFE8B85A
                : value < 35.0f ? 0xFFE65B5B : value < 70.0f ? 0xFFE8B85A : 0xFF63C47A;
        graphics.text(minecraft.font, label, x + 5, y, 0xFFE5E9EF, false);
        graphics.text(minecraft.font, Integer.toString(shown), x + 49, y, 0xFFFFFFFF, false);
        graphics.fill(x + 75, y + 1, x + 125, y + 8, 0xFF353B43);
        graphics.fill(x + 75, y + 1, x + 75 + (int)Math.round(progress * 50.0), y + 8, color);
    }

    public static void applyBody(HumanoidModel<?> model, int entityId) {
        BodyPayload payload = STATES.get(entityId);
        float fat = payload == null ? 0.0f : payload.fat();
        float muscle = payload == null ? 0.0f : payload.muscle();
        model.root().yRot = (float)Math.toRadians(previewModelYaw);
        float fatAmount = Math.max(0.0f, fat) / 100.0f;
        float leanAmount = Math.max(0.0f, -fat) / 100.0f;
        float muscleAmount = Math.max(0.0f, muscle) / 100.0f;
        float torsoWidth = 1.0f - leanAmount * 0.22f + fatAmount + muscleAmount * 0.8f;
        float torsoDepth = 1.0f - leanAmount * 0.22f + fatAmount + muscleAmount * 0.35f;
        float torsoHeight = 1.0f - fatAmount * 0.18f + muscleAmount * 0.12f;
        float armScale = 1.0f - leanAmount * 0.24f + fatAmount * 0.4f + muscleAmount * 0.8f;
        float armHeight = 1.0f + fatAmount * 0.12f + muscleAmount * 0.2f;
        float legScale = 1.0f - leanAmount * 0.24f + fatAmount * 0.4f + muscleAmount * 0.3f;
        float legHeight = 1.0f + fatAmount * 0.08f + muscleAmount * 0.12f;
        float armSpread = (torsoWidth - 1.0f) * 4.0f + (armScale - 1.0f) * 1.5f;
        // The 0.5 gap eases in, so the arms do not jump when fat crosses zero.
        float armOffset = armSpread + Math.min(0.5f, armSpread);

        scale(model.body, torsoWidth, torsoHeight, torsoDepth);
        scale(model.leftArm, armScale, armHeight, armScale);
        scale(model.rightArm, armScale, armHeight, armScale);
        if (armOffset > 0.0f) {
            model.leftArm.x += armOffset;
            model.rightArm.x -= armOffset;
        }
        scale(model.leftLeg, legScale, legHeight, legScale);
        scale(model.rightLeg, legScale, legHeight, legScale);

        if (model instanceof PlayerModel playerModel) {
            shapeBelly(playerModel.body, fat);
            // Armor is a PlayerModel too, but has an empty jacket; it follows the shape without showing bruises.
            if (!playerModel.jacket.hasChild("realisticbody_belly")) return;

            resetOverlayPose(playerModel.hat);
            resetOverlayPose(playerModel.jacket);
            resetOverlayPose(playerModel.leftSleeve);
            resetOverlayPose(playerModel.rightSleeve);
            resetOverlayPose(playerModel.leftPants);
            resetOverlayPose(playerModel.rightPants);

            shapeBelly(playerModel.jacket, fat);

            synchronized (BRUISES) {
                setBruise(playerModel.head, payload, BodyState.Part.HEAD);
                setBruise(playerModel.body, payload, BodyState.Part.TORSO);
                setBruise(playerModel.jacket, payload, BodyState.Part.TORSO);
                setBruise(playerModel.leftArm, payload, BodyState.Part.LEFT_ARM);
                setBruise(playerModel.leftSleeve, payload, BodyState.Part.LEFT_ARM);
                setBruise(playerModel.rightArm, payload, BodyState.Part.RIGHT_ARM);
                setBruise(playerModel.rightSleeve, payload, BodyState.Part.RIGHT_ARM);
                setBruise(playerModel.leftLeg, payload, BodyState.Part.LEFT_LEG);
                setBruise(playerModel.leftPants, payload, BodyState.Part.LEFT_LEG);
                setBruise(playerModel.rightLeg, payload, BodyState.Part.RIGHT_LEG);
                setBruise(playerModel.rightPants, payload, BodyState.Part.RIGHT_LEG);
            }
        }
    }

    static void setPreviewModelYaw(float degrees) {
        previewModelYaw = degrees;
    }

    private static void shapeBelly(ModelPart parent, float fat) {
        if (!parent.hasChild("realisticbody_belly")) return;
        ModelPart belly = parent.getChild("realisticbody_belly");
        float size = BodyState.bellySize(fat);
        belly.visible = size > 0.0f;
        scale(belly, size, size, BodyState.bellyDepth(fat));
    }

    private static void scale(ModelPart part, float x, float y, float z) {
        part.xScale = x;
        part.yScale = y;
        part.zScale = z;
    }

    private static void resetOverlayPose(ModelPart overlay) {
        // Player overlays are children of their base parts, so keep their local pose neutral.
        overlay.loadPose(overlay.getInitialPose());
    }

    private static void setBruise(ModelPart part, BodyPayload payload, BodyState.Part bodyPart) {
        float health = payload == null ? 100.0f : payload.parts().getOrDefault(bodyPart, 100.0f);
        BRUISES.put(part, health);
    }

    public static int tintPart(ModelPart part, int color) {
        Float health;
        synchronized (BRUISES) {
            health = BRUISES.get(part);
        }
        if (health == null || health >= 70.0f) return color;
        float amount = Math.min(0.9f, (70.0f - health) / 70.0f * 2.0f);
        int red = blend((color >> 16) & 255, 150, amount);
        int green = blend((color >> 8) & 255, 45, amount);
        int blue = blend(color & 255, 65, amount);
        return (color & 0xFF000000) | (red << 16) | (green << 8) | blue;
    }

    private static int blend(int original, int tint, float amount) {
        return Math.round(original * (1.0f - amount) + tint * amount);
    }

    public static BodyPayload stateForEntity(int entityId) {
        return STATES.get(entityId);
    }
}
