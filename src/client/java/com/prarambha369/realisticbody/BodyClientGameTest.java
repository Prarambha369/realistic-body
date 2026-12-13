package com.prarambha369.realisticbody;

import java.io.IOException;
import java.nio.file.Path;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.client.CameraType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class BodyClientGameTest implements FabricClientGameTest {
    private static final String[] SHAPES = {"normal", "fat", "muscle", "fat-muscle"};

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            context.runOnClient(client -> {
                client.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                client.options.fov().set(60);
            });

            for (String shape : SHAPES) {
                boolean fat = shape.equals("fat") || shape.equals("fat-muscle");
                boolean muscle = shape.equals("muscle") || shape.equals("fat-muscle");
                setBody(world, fat ? 100.0f : 0.0f, muscle ? 100.0f : 0.0f, shape.equals("fat-muscle"));
                takeView(context, world, shape, "front", 0.0f);
                takeView(context, world, shape, "side", 90.0f);
                if (shape.equals("fat-muscle")) {
                    takeView(context, world, shape, "front", 0.0f);
                    takeScreenshot(context, "realistic-body-fat-muscle-injury");
                }
            }
            context.runOnClient(client -> RealisticBodyClient.setPreviewModelYaw(0.0f));
            setHotbarItems(world);
            world.getConnection().waitForClientboundPackets();
            takeScreenshot(context, "items-hotbar");
        }
    }

    private static void setHotbarItems(TestSingleplayerContext world) {
        world.getServer().runOnServer(server -> {
            ServerPlayer player = world.getConnection().getServerPlayer();
            player.getInventory().setItem(0, new ItemStack(RealisticBody.BANDAGE));
            player.getInventory().setItem(1, new ItemStack(RealisticBody.SPLINT));
            player.getInventory().setSelectedSlot(0);
        });
    }

    private static void setBody(TestSingleplayerContext world, float fat, float muscle, boolean injuredLeg) {
        world.getServer().runOnServer(server -> {
            ServerPlayer player = world.getConnection().getServerPlayer();
            BodyState state = RealisticBody.stateFor(player);
            state.changeFat(fat - state.fat());
            state.changeMuscle(muscle - state.muscle());
            for (BodyState.Part part : BodyState.Part.values()) state.setPartHealth(part, 100.0f);
            if (injuredLeg) state.setPartHealth(BodyState.Part.LEFT_LEG, 45.0f);
            RealisticBody.sync(player, state);
            BodyPersistence.save(player, state);
        });
        world.getConnection().waitForClientboundPackets();
    }

    private static void takeView(ClientGameTestContext context, TestSingleplayerContext world,
                                 String shape, String view, float yaw) {
        context.runOnClient(client -> {
            client.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            client.player.setYRot(0.0f);
            client.player.setYBodyRot(0.0f);
            client.player.setXRot(0.0f);
            RealisticBodyClient.setPreviewModelYaw(yaw);
        });
        context.waitTicks(2);
        world.getConnection().waitForClientboundPackets();
        takeScreenshot(context, "body-shape-" + shape + "-" + view);
    }

    private static void takeScreenshot(ClientGameTestContext context, String name) {
        String screenshotPath = System.getProperty("realisticbody.screenshotDirectory",
                "branding/screenshots");
        Path destination = Path.of(screenshotPath).toAbsolutePath();
        try {
            java.nio.file.Files.createDirectories(destination);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create screenshot directory " + destination, exception);
        }
        context.takeScreenshot(TestScreenshotOptions.of(name)
                .disableCounterPrefix()
                .withDestinationDir(destination));
    }
}
