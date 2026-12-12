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
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.client.model.geom.ModelPart;

import java.util.EnumMap;
import java.util.Map;
import java.util.WeakHashMap;

public final class RealisticBodyClient implements ClientModInitializer {
    private static final Map<Integer, BodyPayload> STATES = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Map<ModelPart, Float> BRUISES = new WeakHashMap<>();
    private static boolean visible = true;
    private static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.realisticbody.toggle",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_B,
                KeyMapping.Category.register(Identifier.parse(RealisticBody.MOD_ID + ":category"))));

        ClientPlayNetworking.registerGlobalReceiver(BodyPayload.TYPE, (payload, context) -> {
            STATES.put(payload.entityId(), payload);
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> STATES.clear());
        ClientTickEvents.END_CLIENT_TICK.register(ScreenshotAutomation::tick);

        HudElementRegistry.addLast(Identifier.parse(RealisticBody.MOD_ID + ":hud"), graphics -> {
            while (toggleKey.consumeClick()) visible = !visible;
            if (!visible) return;
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null) return;
            BodyPayload payload = STATES.get(minecraft.player.getId());
            if (payload == null) return;

            int x = 8;
            int y = minecraft.getWindow().getGuiScaledHeight() - 96;
            graphics.fill(x - 4, y - 4, x + 82, y + 64, 0xA0181818);
            graphics.text(minecraft.font, "BODY", x + 24, y, 0xFFFFFFFF, false);
            drawPart(graphics, minecraft, x + 38, y + 18, "H", payload.parts().get(BodyState.Part.HEAD));
            drawPart(graphics, minecraft, x + 38, y + 30, "T", payload.parts().get(BodyState.Part.TORSO));
            drawPart(graphics, minecraft, x + 24, y + 30, "LA", payload.parts().get(BodyState.Part.LEFT_ARM));
            drawPart(graphics, minecraft, x + 52, y + 30, "RA", payload.parts().get(BodyState.Part.RIGHT_ARM));
            drawPart(graphics, minecraft, x + 31, y + 48, "LL", payload.parts().get(BodyState.Part.LEFT_LEG));
            drawPart(graphics, minecraft, x + 45, y + 48, "RL", payload.parts().get(BodyState.Part.RIGHT_LEG));
            graphics.text(minecraft.font, "F:" + (int)payload.fat() + " M:" + (int)payload.muscle(),
                    x + 4, y + 58, 0xFFE5E5E5, false);
        });
    }

    private static void drawPart(GuiGraphicsExtractor graphics, Minecraft minecraft, int x, int y,
                                 String label, Float health) {
        int value = health == null ? 100 : Math.round(health);
        int color = value < 35 ? 0xFFFF5050 : value < 70 ? 0xFFFFCC66 : 0xFF66CC66;
        graphics.fill(x - 1, y - 1, x + 13, y + 11, color);
        graphics.text(minecraft.font, label + ":" + value, x + 1, y + 2, 0xFF000000, false);
    }

    public static void applyBody(PlayerModel model, int entityId) {
        BodyPayload payload = STATES.get(entityId);
        float fat = payload == null ? 0.0f : payload.fat();
        float muscle = payload == null ? 0.0f : payload.muscle();
        float torsoScale = Math.max(0.78f, Math.min(1.30f, 1.0f + fat * 0.0025f + muscle * 0.0004f));
        float limbScale = Math.max(0.76f, Math.min(1.28f, 1.0f + fat * 0.0016f + muscle * 0.0016f));
        float muscleLimbScale = Math.max(0.76f, Math.min(1.28f,
                1.0f + Math.max(-100.0f, fat) * 0.0016f + muscle * 0.0024f));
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
