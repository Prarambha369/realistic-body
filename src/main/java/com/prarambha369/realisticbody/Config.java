package com.prarambha369.realisticbody;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Config {
    private static final Logger LOGGER = LoggerFactory.getLogger(RealisticBody.MOD_ID);

    public float speed = 1.0f;
    public boolean hudEnabled = true;

    public static Config load() {
        Config config = new Config();
        Path path = Path.of("config", "realisticbody.properties");
        try {
            if (!Files.exists(path)) {
                Files.createDirectories(path.getParent());
                Files.writeString(path, "changeSpeed=1.0\nhudEnabled=true\n", StandardCharsets.UTF_8);
            } else {
                for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                    if (line.startsWith("changeSpeed=")) {
                        config.speed = Float.parseFloat(line.substring("changeSpeed=".length()));
                        config.speed = Math.max(0.0f, Math.min(100.0f, config.speed));
                    } else if (line.startsWith("hudEnabled=")) {
                        config.hudEnabled = Boolean.parseBoolean(line.substring("hudEnabled=".length()));
                    }
                }
            }
        } catch (IOException | RuntimeException exception) {
            LOGGER.warn("Could not load Realistic Body config from {}", path, exception);
        }
        return config;
    }
}
