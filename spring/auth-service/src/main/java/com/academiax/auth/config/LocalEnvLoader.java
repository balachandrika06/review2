package com.academiax.auth.config;

import java.io.IOException;
import java.nio.file.*;

public final class LocalEnvLoader {
    private LocalEnvLoader() {}
    public static void load() {
        Path file = Paths.get(".env");
        if (!Files.isRegularFile(file)) return;
        try {
            for (String line : Files.readAllLines(file)) {
                String value = line.trim();
                if (value.isEmpty() || value.startsWith("#") || !value.contains("=")) continue;
                String[] pair = value.split("=", 2);
                if (System.getProperty(pair[0]) == null && System.getenv(pair[0]) == null) {
                    System.setProperty(pair[0], pair[1]);
                }
            }
        } catch (IOException error) {
            System.err.println("Unable to read local .env: " + error.getMessage());
        }
    }
}
