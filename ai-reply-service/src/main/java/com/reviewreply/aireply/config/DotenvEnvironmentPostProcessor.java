package com.reviewreply.aireply.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads project-root .env into Spring Environment (mvn spring-boot:run does not read .env by default).
 */
public class DotenvEnvironmentPostProcessor implements EnvironmentPostProcessor {

    private static final String PROPERTY_SOURCE_NAME = "dotenv";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        for (Path envFile : resolveEnvFileCandidates()) {
            if (!Files.isRegularFile(envFile)) {
                continue;
            }
            try {
                Map<String, Object> properties = loadEnvFile(envFile);
                if (!properties.isEmpty()) {
                    environment.getPropertySources().addFirst(new MapPropertySource(PROPERTY_SOURCE_NAME, properties));
                }
                return;
            } catch (IOException ex) {
                throw new IllegalStateException("Failed to load " + envFile.toAbsolutePath(), ex);
            }
        }
    }

    private List<Path> resolveEnvFileCandidates() {
        String userDir = System.getProperty("user.dir", ".");
        return List.of(
                Paths.get(userDir, ".env"),
                Paths.get(userDir, "..", ".env").normalize(),
                Paths.get(".env"),
                Paths.get("..", ".env").normalize()
        );
    }

    private Map<String, Object> loadEnvFile(Path envFile) throws IOException {
        Map<String, Object> properties = new HashMap<>();
        for (String line : Files.readAllLines(envFile)) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            int equalsIndex = trimmed.indexOf('=');
            if (equalsIndex <= 0) {
                continue;
            }
            String key = trimmed.substring(0, equalsIndex).trim();
            String value = trimmed.substring(equalsIndex + 1).trim();
            if ((value.startsWith("\"") && value.endsWith("\""))
                    || (value.startsWith("'") && value.endsWith("'"))) {
                value = value.substring(1, value.length() - 1);
            }
            properties.put(key, value);
        }
        return properties;
    }
}
