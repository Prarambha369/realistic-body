package com.prarambha369.realisticbody;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

import java.io.File;

final class ScreenshotAutomation {
    private static final String[] NAMES = {"realisticbody-normal", "realisticbody-fat",
            "realisticbody-muscled", "realisticbody-injured"};
    private static int stage;
    private static int stableTicks;
    private static boolean started;

    private ScreenshotAutomation() {}

    static void tick(Minecraft client) {
        if (!"1".equals(System.getenv("REALISTICBODY_CAPTURE"))
                || client.player == null || client.level == null || client.getConnection() == null) return;

        client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        if (!started) {
            started = true;
            client.getConnection().sendCommand("body set fat 0");
            client.getConnection().sendCommand("body set muscle 0");
            client.getConnection().sendCommand("body set head 100");
            return;
        }

        BodyPayload state = RealisticBodyClient.stateForEntity(client.player.getId());
        if (state == null || !matches(stage, state)) {
            stableTicks = 0;
            return;
        }
        if (++stableTicks < 30) return;

        File gameParent = new File(client.gameDirectory, "..");
        Screenshot.grab(gameParent, NAMES[stage], client.gameRenderer.mainRenderTarget(), 1,
                result -> System.out.println("Captured " + result.getString()));
        stableTicks = 0;
        stage++;

        switch (stage) {
            case 1 -> client.getConnection().sendCommand("body set fat 100");
            case 2 -> {
                client.getConnection().sendCommand("body set fat 0");
                client.getConnection().sendCommand("body set muscle 100");
            }
            case 3 -> {
                client.getConnection().sendCommand("body set fat 0");
                client.getConnection().sendCommand("body set muscle 0");
                client.getConnection().sendCommand("body set head 20");
            }
            default -> {}
        }
    }

    private static boolean matches(int stage, BodyPayload state) {
        return switch (stage) {
            case 0 -> Math.abs(state.fat()) < 2 && Math.abs(state.muscle()) < 2
                    && state.parts().getOrDefault(BodyState.Part.HEAD, 100.0f) > 95.0f;
            case 1 -> state.fat() > 95.0f;
            case 2 -> state.muscle() > 95.0f;
            case 3 -> state.parts().getOrDefault(BodyState.Part.HEAD, 100.0f) < 30.0f;
            default -> false;
        };
    }
}
