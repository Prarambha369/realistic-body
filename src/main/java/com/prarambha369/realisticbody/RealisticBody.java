package com.prarambha369.realisticbody;

import com.mojang.brigadier.arguments.FloatArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.PermissionSet;

import java.util.Map;
import java.util.UUID;

public final class RealisticBody implements ModInitializer {
    public static final String MOD_ID = "realisticbody";
    public static final Map<UUID, BodyState> STATES = new java.util.concurrent.ConcurrentHashMap<>();
    public static final Config CONFIG = Config.load();

    public static final net.minecraft.world.item.Item BANDAGE = Registry.register(
            BuiltInRegistries.ITEM, Identifier.parse(MOD_ID + ":bandage"), new BandageItem(new Item.Properties()));
    public static final net.minecraft.world.item.Item SPLINT = Registry.register(
            BuiltInRegistries.ITEM, Identifier.parse(MOD_ID + ":splint"), new SplintItem(new Item.Properties()));

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.clientboundPlay().register(BodyPayload.TYPE, BodyPayload.STREAM_CODEC);
        ServerTickEvents.END_SERVER_TICK.register(this::tickServer);
        ServerEntityEvents.EQUIPMENT_CHANGE.register((living, slot, from, to) -> {});
        registerCommands();
    }

    public static BodyState stateFor(ServerPlayer player) {
        UUID id = player.getUUID();
        BodyState state = STATES.computeIfAbsent(id, key -> BodyPersistence.load(player));
        if (state == null) state = new BodyState();
        STATES.put(id, state);
        return state;
    }

    private void tickServer(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            BodyState state = stateFor(player);
            if (server.getTickCount() % 20 == 0) {
                float speed = CONFIG.speed;
                float saturation = player.getFoodData().getSaturationLevel();
                if (player.getFoodData().getFoodLevel() >= 18 && saturation > 5.0f) state.changeFat(0.03f * speed);
                if (player.getFoodData().getFoodLevel() <= 6) state.changeFat(-0.04f * speed);

                boolean active = player.isSprinting() || player.isSwimming() || player.isInWater();
                if (active) state.changeMuscle(0.04f * speed);
                else state.changeMuscle(-0.01f * speed);

                for (BodyState.Part part : BodyState.Part.values()) {
                    if (state.partHealth(part) < 100.0f) state.heal(part, 0.015f * speed);
                }
                applyInjuryEffects(player, state);
                sync(player, state);
                BodyPersistence.save(player, state);
            }
        }
    }

    private static void applyInjuryEffects(ServerPlayer player, BodyState state) {
        if (state.partHealth(BodyState.Part.LEFT_LEG) < 35.0f
                || state.partHealth(BodyState.Part.RIGHT_LEG) < 35.0f) {
            player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 1, true, false));
        }
        if (state.partHealth(BodyState.Part.HEAD) < 35.0f
                && player.getRandom().nextFloat() < 0.10f) {
            player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 100, 0, true, false));
        }
    }

    public static void sync(ServerPlayer player, BodyState state) {
        BodyPayload payload = new BodyPayload(player.getId(), state.fat(), state.muscle(), state.partsSnapshot());
        for (ServerPlayer receiver : player.level().getServer().getPlayerList().getPlayers()) {
            ServerPlayNetworking.send(receiver, payload);
        }
    }

    public static void damage(ServerPlayer player, BodyState.Part part, float amount) {
        BodyState state = stateFor(player);
        state.damage(part, amount);
        sync(player, state);
    }

    private void registerCommands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            var body = Commands.literal("body").requires(source ->
                    source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER));
            body.then(Commands.literal("get").executes(context -> {
                ServerPlayer p = context.getSource().getPlayerOrException();
                BodyState s = stateFor(p);
                context.getSource().sendSuccess(() -> Component.literal("Fat " + s.fat()
                        + ", muscle " + s.muscle() + ", parts " + s.partsSnapshot()), false);
                return 1;
            }));

            var set = Commands.literal("set");
            set.then(Commands.literal("fat").then(Commands.argument("value",
                    FloatArgumentType.floatArg(-100, 100)).executes(context -> {
                ServerPlayer p = context.getSource().getPlayerOrException();
                float value = FloatArgumentType.getFloat(context, "value");
                BodyState s = stateFor(p);
                s.changeFat(value - s.fat());
                sync(p, s);
                return 1;
            })));
            set.then(Commands.literal("muscle").then(Commands.argument("value",
                    FloatArgumentType.floatArg(-100, 100)).executes(context -> {
                ServerPlayer p = context.getSource().getPlayerOrException();
                float value = FloatArgumentType.getFloat(context, "value");
                BodyState s = stateFor(p);
                s.changeMuscle(value - s.muscle());
                sync(p, s);
                return 1;
            })));
            for (BodyState.Part part : BodyState.Part.values()) {
                set.then(Commands.literal(part.name().toLowerCase(java.util.Locale.ROOT))
                        .then(Commands.argument("health", FloatArgumentType.floatArg(0, 100))
                                .executes(context -> {
                                    ServerPlayer p = context.getSource().getPlayerOrException();
                                    float health = FloatArgumentType.getFloat(context, "health");
                                    BodyState state = stateFor(p);
                                    state.setPartHealth(part, health);
                                    sync(p, state);
                                    return 1;
                                })));
            }
            body.then(set);
            dispatcher.register(body);
        });
    }
}
