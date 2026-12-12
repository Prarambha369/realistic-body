package com.prarambha369.realisticbody;

import java.io.IOException;
import java.nio.file.Path;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.CameraType;

public final class BodyClientGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getServer().runOnServer(server -> {
                var player = world.getConnection().getServerPlayer();
                BodyState state = RealisticBody.stateFor(player);
                state.changeFat(100.0f);
                state.changeMuscle(100.0f);
                state.setPartHealth(BodyState.Part.LEFT_LEG, 45.0f);
                RealisticBody.sync(player, state);
                BodyPersistence.save(player, state);
            });
            world.getConnection().waitForClientboundPackets();
            context.runOnClient(client -> {
                client.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            });
            context.waitTicks(2);
            String screenshotPath = System.getProperty("realisticbody.screenshotDirectory",
                    "branding/screenshots");
            Path destination = Path.of(screenshotPath).toAbsolutePath();
            try {
                java.nio.file.Files.createDirectories(destination);
            } catch (IOException exception) {
                throw new IllegalStateException("Could not create screenshot directory " + destination, exception);
            }
            context.takeScreenshot(TestScreenshotOptions.of("realistic-body-fat-muscle-injury")
                    .disableCounterPrefix()
                    .withDestinationDir(destination));
        }
    }
}
