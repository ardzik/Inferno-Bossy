package dev.ardzik.infernobossy.config;

import dev.ardzik.infernobossy.BossPlugin;
import dev.ardzik.infernobossy.boss.Boss;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.logging.Logger;

public class ConfigManager {

    private final BossPlugin plugin;
    private final Logger logger;

    private Settings settings;
    private Messages messages;

    public ConfigManager(BossPlugin plugin) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
    }

    public void loadAndSetup() {
        setupDefaults();
        loadSettings();
        loadMessages();
    }

    public void loadSettings() {
        File file = plugin.getDataFolder().toPath().resolve("config.yml").toFile();
        final YamlConfigurationLoader loader = YamlConfigurationLoader.builder().file(file).build();
        try {
            final CommentedConfigurationNode node = loader.load();
            this.settings = Objects.requireNonNullElse(node.get(Settings.class), new Settings());
            loader.save(node); // Zapisuje, aby dodać brakujące pola z domyślnych wartości
        } catch (ConfigurateException e) {
            logger.severe("Nie udalo sie zaladowac pliku config.yml! Uzywam domyslnych wartosci.");
            e.printStackTrace();
            this.settings = new Settings();
        }
    }

    public void loadMessages() {
        File file = plugin.getDataFolder().toPath().resolve("messages.yml").toFile();
        final YamlConfigurationLoader loader = YamlConfigurationLoader.builder().file(file).build();
        try {
            final CommentedConfigurationNode node = loader.load();
            this.messages = Objects.requireNonNullElse(node.get(Messages.class), new Messages());
            loader.save(node);
        } catch (ConfigurateException e) {
            logger.severe("Nie udalo sie zaladowac pliku messages.yml! Uzywam domyslnych wartosci.");
            e.printStackTrace();
            this.messages = new Messages();
        }
    }

    public Boss loadBossFromFile(File file) {
        final YamlConfigurationLoader loader = YamlConfigurationLoader.builder().file(file).build();
        try {
            return loader.load().get(Boss.class);
        } catch (ConfigurateException e) {
            logger.severe("Błąd parsowania pliku bossa " + file.getName() + ": " + e.getMessage());
            return null;
        }
    }

    private void setupDefaults() {
        saveDefault("config.yml");
        saveDefault("messages.yml");
        saveDefault("bosses/example_golem.yml");
    }

    private void saveDefault(String resourcePath) {
        Path path = plugin.getDataFolder().toPath().resolve(resourcePath);
        if (Files.notExists(path)) {
            try {
                if(path.getParent() != null) Files.createDirectories(path.getParent());

                try (InputStream stream = plugin.getResource(resourcePath)) {
                    if (stream == null) {
                        logger.severe("Nie mozna znalezc zasobu: " + resourcePath);
                        return;
                    }
                    Files.copy(stream, path);
                }
            } catch (IOException e) {
                logger.severe("Nie udalo sie zapisac domyslnego zasobu: " + resourcePath);
                e.printStackTrace();
            }
        }
    }

    public Settings getSettings() {
        return settings;
    }

    public Messages getMessages() {
        return messages;
    }
}