package com.prarambha369.realisticbody;

import net.minecraft.server.level.ServerPlayer;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class BodyPersistence {
    private BodyPersistence() {}

    private static Path file(ServerPlayer player) {
        return player.level().getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
                .resolve("realisticbody").resolve(player.getUUID() + ".txt");
    }

    public static BodyState load(ServerPlayer player) {
        try {
            Path path = file(player);
            if (Files.exists(path)) return BodyState.decode(Files.readString(path, StandardCharsets.UTF_8));
        } catch (Exception ignored) {}
        return new BodyState();
    }

    public static void save(ServerPlayer player, BodyState state) {
        try {
            Path path = file(player);
            Files.createDirectories(path.getParent());
            Files.writeString(path, state.encode(), StandardCharsets.UTF_8);
        } catch (Exception ignored) {}
    }
}
