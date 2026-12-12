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

    public static void applyBody(PlayerModel model, int entityId) {
        BodyPayload payload = STATES.get(entityId);
        float fat = payload == null ? 0.0f : payload.fat();
        float muscle = payload == null ? 0.0f : payload.muscle();
        float torsoScale = Math.max(0.78f, Math.min(1.30f, 1.0f + fat * 0.0025f + muscle * 0.0004f));
        float limbScale = Math.max(0.76f, Math.min(1.28f, 1.0f + fat * 0.0016f + muscle * 0.0016f));
        float muscleLimbScale = Math.max(0.76f, Math.min(1.28f, 1.0f + muscle * 0.0032f));
        float torsoHeightScale = Math.max(0.82f, Math.min(1.12f,
                1.0f + fat * 0.0008f + muscle * 0.0005f));
        float limbHeightScale = Math.max(0.82f, Math.min(1.15f,
                1.0f + muscle * 0.0005f));

        scale(model.body, torsoScale, torsoHeightScale, torsoScale);
        scale(model.jacket, torsoScale, torsoHeightScale, torsoScale);
        scale(model.leftArm, muscleLimbScale, limbHeightScale, muscleLimbScale);
        scale(model.rightArm, muscleLimbScale, limbHeightScale, muscleLimbScale);
        scale(model.leftSleeve, muscleLimbScale, limbHeightScale, muscleLimbScale);
        scale(model.rightSleeve, muscleLimbScale, limbHeightScale, muscleLimbScale);
        scale(model.leftLeg, limbScale, limbHeightScale, limbScale);
        scale(model.rightLeg, limbScale, limbHeightScale, limbScale);
        scale(model.leftPants, limbScale, limbHeightScale, limbScale);
        scale(model.rightPants, limbScale, limbHeightScale, limbScale);

        synchronized (BRUISES) {
            setBruise(model.head, payload, BodyState.Part.HEAD);
            setBruise(model.body, payload, BodyState.Part.TORSO);
            setBruise(model.jacket, payload, BodyState.Part.TORSO);
            setBruise(model.leftArm, payload, BodyState.Part.LEFT_ARM);
            setBruise(model.leftSleeve, payload, BodyState.Part.LEFT_ARM);
            setBruise(model.rightArm, payload, BodyState.Part.RIGHT_ARM);
            setBruise(model.rightSleeve, payload, BodyState.Part.RIGHT_ARM);
            setBruise(model.leftLeg, payload, BodyState.Part.LEFT_LEG);
            setBruise(model.leftPants, payload, BodyState.Part.LEFT_LEG);
            setBruise(model.rightLeg, payload, BodyState.Part.RIGHT_LEG);
            setBruise(model.rightPants, payload, BodyState.Part.RIGHT_LEG);
        }
    }

    private static void scale(ModelPart part, float x, float y, float z) {
        part.xScale = x;
        part.yScale = y;
        part.zScale = z;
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
        float amount = Math.min(0.62f, (70.0f - health) / 70.0f * 0.62f);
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
