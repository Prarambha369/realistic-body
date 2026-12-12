package com.prarambha369.realisticbody;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    public float speed = 1.0f;

    public static Config load() {
        Config config = new Config();
        Path path = Path.of("config", "realisticbody.properties");
        try {
            if (!Files.exists(path)) {
                Files.createDirectories(path.getParent());
                Files.writeString(path, "changeSpeed=1.0\n", StandardCharsets.UTF_8);
            } else {
                for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                    if (line.startsWith("changeSpeed=")) {
                        config.speed = Float.parseFloat(line.substring("changeSpeed=".length()));
                        config.speed = Math.max(0.0f, Math.min(100.0f, config.speed));
                    }
                }
            }
        } catch (IOException | RuntimeException ignored) {
        }
        return config;
    }
}
