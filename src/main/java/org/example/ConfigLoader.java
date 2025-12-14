package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;

/**
 * Singleton class responsible for loading and caching application configuration from a YAML file.
 */
@Slf4j
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class ConfigLoader {
    @Getter
    private static ConfigLoader instance = new ConfigLoader();
    private AppConfig config;

    public AppConfig load() {
        if (config != null) {
            return config;
        }

        log.trace("Trying to load configuration from application.yml");

        try (InputStream inputStream = ConfigLoader.class
                .getClassLoader()
                .getResourceAsStream("application.yml")) {

            if (inputStream == null) {
                throw new RuntimeException("Can't find configuration file: application.yml");
            }

            log.trace("Parsing configuration file...");

            ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            config = mapper.readValue(inputStream, AppConfig.class);

            log.debug("Configuration successfully loaded. Now it is cached in {}", this.getClass().getName());
            return config;

        } catch (Exception e) {
            log.error("Configuration loading error", e);
            throw new RuntimeException("Configuration loading error", e);
        }
    }

}
