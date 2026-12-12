package com.prarambha369.realisticbody;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.MinecraftServer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BodyPersistence {
    private static final Logger LOGGER = LoggerFactory.getLogger(RealisticBody.MOD_ID);

    private BodyPersistence() {}

    private static Path file(MinecraftServer server, UUID playerId) {
        return server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
                .resolve("realisticbody").resolve(playerId + ".txt");
    }

    public static BodyState load(ServerPlayer player) {
        return load(player.level().getServer(), player.getUUID());
    }

    public static BodyState load(MinecraftServer server, UUID playerId) {
        Path path = file(server, playerId);
        try {
            if (Files.exists(path)) return BodyState.decode(Files.readString(path, StandardCharsets.UTF_8));
        } catch (IOException exception) {
            LOGGER.error("Could not load body state for player {} from {}", playerId, path, exception);
        }
        return new BodyState();
    }

    public static void save(ServerPlayer player, BodyState state) {
        save(player.level().getServer(), player.getUUID(), state);
    }

    public static void save(MinecraftServer server, UUID playerId, BodyState state) {
        Path path = file(server, playerId);
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, state.encode(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            LOGGER.error("Could not save body state for player {} to {}", playerId, path, exception);
        }
    }
}
