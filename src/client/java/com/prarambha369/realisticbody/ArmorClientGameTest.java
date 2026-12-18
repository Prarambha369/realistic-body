package com.prarambha369.realisticbody;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerCapeModel;
import net.minecraft.client.model.player.PlayerEarsModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Renders armored players in the real client. Run: ./gradlew runBodyClientGameTest */
public final class ArmorClientGameTest implements FabricClientGameTest {
    private static final Map<EquipmentSlot, Item> ARMOR = Map.of(
            EquipmentSlot.HEAD, Items.IRON_HELMET,
            EquipmentSlot.CHEST, Items.DIAMOND_CHESTPLATE,
            EquipmentSlot.LEGS, Items.DIAMOND_LEGGINGS,
            EquipmentSlot.FEET, Items.DIAMOND_BOOTS);
    private static final int OTHER_PLAYER_ID = 1_000_000;

    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getConnection().waitForChunksRender();
            context.runOnClient(client -> {
                client.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                client.options.fov().set(60);
                client.player.setYRot(0.0f);
                client.player.setYBodyRot(0.0f);
                client.player.setXRot(0.0f);
            });
            context.getInput().pressKey(InputConstants.KEY_F1);

            setBody(world, 100.0f, 0.0f);
            for (EquipmentSlot slot : List.of(EquipmentSlot.FEET, EquipmentSlot.HEAD,
                    EquipmentSlot.CHEST, EquipmentSlot.LEGS)) {
                equip(world, List.of(slot));
                screenshot(context, "armor-fat-" + slot.getName());
            }
            equip(world, ARMOR.keySet());
            setBody(world, 0.0f, 0.0f);
            views(context, "normal");
            setBody(world, -100.0f, 0.0f);
            views(context, "lean");
            setBody(world, 0.0f, 100.0f);
            views(context, "muscle");
            setBody(world, 100.0f, 0.0f);
            views(context, "fat");

            checkArmorFollowsBody(context);

            context.getInput().pressKey(InputConstants.KEY_F1);
            context.getInput().pressKey(options -> options.keyInventory);
            context.waitForScreen(InventoryScreen.class);
            screenshot(context, "armor-inventory");
            context.setScreen(() -> null);

            context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
            screenshot(context, "armor-first-person");

            context.runOnClient(client -> client.options.setCameraType(CameraType.THIRD_PERSON_FRONT));
            context.getInput().pressKey(InputConstants.KEY_F1);
            addOtherPlayer(context, world, PlayerModelType.SLIM, OTHER_PLAYER_ID, -2.5);
            addOtherPlayer(context, world, PlayerModelType.WIDE, OTHER_PLAYER_ID + 1, 2.5);
            screenshot(context, "armor-other-players-slim-and-wide");
        }
    }

    private static void setBody(TestSingleplayerContext world, float fat, float muscle) {
        world.getServer().runOnServer(server -> {
            ServerPlayer player = world.getConnection().getServerPlayer();
            BodyState state = RealisticBody.stateFor(player);
            state.changeFat(fat - state.fat());
            state.changeMuscle(muscle - state.muscle());
            RealisticBody.sync(player, state);
        });
        world.getConnection().waitForClientboundPackets();
    }

    private static void equip(TestSingleplayerContext world, Iterable<EquipmentSlot> slots) {
        world.getServer().runOnServer(server -> {
            ServerPlayer player = world.getConnection().getServerPlayer();
            ARMOR.keySet().forEach(slot -> player.setItemSlot(slot, ItemStack.EMPTY));
            wear(player, slots);
        });
    }

    private static void wear(LivingEntity entity, Iterable<EquipmentSlot> slots) {
        slots.forEach(slot -> entity.setItemSlot(slot, new ItemStack(ARMOR.get(slot))));
    }

    /** Adds a client-side player, the same class the game uses for everyone else on a server. */
    private static void addOtherPlayer(ClientGameTestContext context, TestSingleplayerContext world,
                                       PlayerModelType type, int id, double offset) {
        context.runOnClient(client -> {
            int seed = 0;
            while (DefaultPlayerSkin.get(new UUID(0, seed)).model() != type) seed++;
            RemotePlayer other = new RemotePlayer(client.level, new GameProfile(new UUID(0, seed), type.name()));
            other.setId(id);
            other.snapTo(client.player.getX() + offset, client.player.getY(), client.player.getZ(), 0.0f, 0.0f);
            other.setYBodyRot(0.0f);
            other.setYHeadRot(0.0f);
            wear(other, ARMOR.keySet());
            client.level.addEntity(other);
            check(other.getSkin().model() == type, "other player does not use the " + type + " model");
        });
        world.getServer().runOnServer(server -> ServerPlayNetworking.send(world.getConnection().getServerPlayer(),
                new BodyPayload(id, 100.0f, 0.0f, Map.of())));
        world.getConnection().waitForClientboundPackets();
    }

    private static void checkArmorFollowsBody(ClientGameTestContext context) {
        context.runOnClient(client -> {
            EntityModelSet models = client.getEntityModels();
            AvatarRenderState state = (AvatarRenderState) client.getEntityRenderDispatcher()
                    .extractEntity(client.player, 1.0f);
            for (boolean slim : new boolean[] {false, true}) {
                PlayerModel skin = new PlayerModel(
                        models.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);
                skin.setupAnim(state);
                check(skin.body.xScale > 1.9f, "fat body was not widened");
                for (EquipmentSlot slot : ARMOR.keySet()) {
                    PlayerModel armor = new PlayerModel(models.bakeLayer(
                            (slim ? ModelLayers.PLAYER_SLIM_ARMOR : ModelLayers.PLAYER_ARMOR).get(slot)), slim);
                    armor.setupAnim(state);
                    String label = (slim ? "slim " : "wide ") + slot.getName() + " armor does not follow the ";
                    checkSamePose(skin.head, armor.head, label + "head");
                    checkSamePose(skin.body, armor.body, label + "body");
                    checkSamePose(skin.leftArm, armor.leftArm, label + "left arm");
                    checkSamePose(skin.rightArm, armor.rightArm, label + "right arm");
                    checkSamePose(skin.leftLeg, armor.leftLeg, label + "left leg");
                    checkSamePose(skin.rightLeg, armor.rightLeg, label + "right leg");
                    if (slot == EquipmentSlot.CHEST) {
                        ModelPart belly = armor.body.getChild("realisticbody_belly");
                        check(belly.visible, label + "belly");
                        checkSamePose(skin.body.getChild("realisticbody_belly"), belly, label + "belly");
                    }
                }
            }
            new PlayerCapeModel(models.bakeLayer(ModelLayers.PLAYER_CAPE)).setupAnim(state);
            new PlayerEarsModel(models.bakeLayer(ModelLayers.PLAYER_EARS)).setupAnim(state);
        });
    }

    private static void checkSamePose(ModelPart skin, ModelPart armor, String message) {
        check(skin.storePose().equals(armor.storePose()), message);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void views(ClientGameTestContext context, String shape) {
        screenshot(context, "armor-" + shape + "-front");
        context.runOnClient(client -> RealisticBodyClient.setPreviewModelYaw(90.0f));
        screenshot(context, "armor-" + shape + "-side");
        context.runOnClient(client -> RealisticBodyClient.setPreviewModelYaw(0.0f));
    }

    private static void screenshot(ClientGameTestContext context, String name) {
        context.waitTicks(5);
        context.takeScreenshot(TestScreenshotOptions.of(name).disableCounterPrefix());
    }
}
