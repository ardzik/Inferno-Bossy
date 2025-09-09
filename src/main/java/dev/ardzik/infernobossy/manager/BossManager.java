package dev.ardzik.infernobossy.manager;

import dev.ardzik.infernobossy.BossPlugin;
import dev.ardzik.infernobossy.boss.Boss;
import dev.ardzik.infernobossy.boss.BossController;
import dev.ardzik.infernobossy.boss.skill.Skill;
import dev.ardzik.infernobossy.config.ConfigManager;
import dev.ardzik.infernobossy.utility.ChatUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.LivingEntity;
import org.bukkit.persistence.PersistentDataType;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.File;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

public class BossManager {
    private final BossPlugin plugin;
    private final Logger logger;
    private final ConfigManager configManager;
    private final SkillManager skillManager;
    private final Map<String, Boss> registeredBosses = new HashMap<>();
    private final Map<String, List<Skill>> bossSkills = new HashMap<>();
    private final Map<UUID, BossController> activeBosses = new HashMap<>();

    public BossManager(BossPlugin plugin, ConfigManager configManager, SkillManager skillManager) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        this.configManager = configManager;
        this.skillManager = skillManager;
    }

    public void loadBosses() {
        registeredBosses.clear();
        bossSkills.clear();
        File bossesFolder = new File(plugin.getDataFolder(), "bosses");
        if (!bossesFolder.exists() || !bossesFolder.isDirectory() || bossesFolder.listFiles() == null) {
            return;
        }

        for (File file : Objects.requireNonNull(bossesFolder.listFiles((dir, name) -> name.endsWith(".yml")))) {
            final YamlConfigurationLoader loader = YamlConfigurationLoader.builder().file(file).build();
            try {
                ConfigurationNode rootNode = loader.load();
                Boss boss = rootNode.get(Boss.class);
                if (boss != null) {
                    List<? extends ConfigurationNode> skillNodes = rootNode.node("skills").childrenList();
                    List<Skill> skills = skillManager.parseSkills(skillNodes);

                    registeredBosses.put(boss.id().toLowerCase(), boss);
                    bossSkills.put(boss.id().toLowerCase(), skills);
                    logger.info("Załadowano bossa: " + boss.id() + " z " + skills.size() + " umiejętnościami.");
                }
            } catch (ConfigurateException e) {
                logger.severe("Błąd parsowania pliku bossa " + file.getName() + ": " + e.getMessage());
            }
        }
    }

    public void spawnBoss(Boss boss, Location location) {
        if (location.getWorld() == null) {
            logger.severe("Nie można przywołać bossa w świecie, który jest nullem!");
            return;
        }
        LivingEntity entity = (LivingEntity) location.getWorld().spawnEntity(location, boss.entityType());
        entity.setCustomName(ChatUtil.color(boss.displayName()));
        entity.setCustomNameVisible(true);
        Objects.requireNonNull(entity.getAttribute(Attribute.GENERIC_MAX_HEALTH)).setBaseValue(boss.stats().health());
        entity.setHealth(boss.stats().health());
        Objects.requireNonNull(entity.getAttribute(Attribute.GENERIC_MOVEMENT_SPEED)).setBaseValue(boss.stats().speed());
        Objects.requireNonNull(entity.getAttribute(Attribute.GENERIC_ATTACK_DAMAGE)).setBaseValue(boss.stats().damage());
        entity.getPersistentDataContainer().set(BossPlugin.BOSS_KEY, PersistentDataType.STRING, boss.id());

        List<Skill> skills = bossSkills.getOrDefault(boss.id().toLowerCase(), Collections.emptyList());
        BossController controller = new BossController(boss, skills, entity);
        activeBosses.put(entity.getUniqueId(), controller);
        controller.startTicking();

        broadcastSpawnMessage(boss, location);
        logger.info("Przywołano bossa " + boss.id());
    }

    private void broadcastSpawnMessage(Boss boss, Location location) {
        File bossFile = new File(plugin.getDataFolder(), "bosses/" + boss.id() + ".yml");
        if (!bossFile.exists()) return;
        final YamlConfigurationLoader loader = YamlConfigurationLoader.builder().file(bossFile).build();
        try {
            ConfigurationNode rootNode = loader.load();
            String broadcastMessage = rootNode.node("messages", "on-spawn-broadcast").getString("");
            if (broadcastMessage != null && !broadcastMessage.isEmpty()) {
                String formattedMessage = broadcastMessage
                        .replace("{bossName}", boss.displayName())
                        .replace("{world}", location.getWorld().getName())
                        .replace("{x}", String.format("%.0f", location.getX()))
                        .replace("{y}", String.format("%.0f", location.getY()))
                        .replace("{z}", String.format("%.0f", location.getZ()));
                Bukkit.broadcast(ChatUtil.format(formattedMessage));
            }
        } catch (Exception e) {
            logger.severe("Błąd przy wczytywaniu wiadomości o spawnie dla bossa " + boss.id());
            e.printStackTrace();
        }
    }

    public void spawnBossAtRandomLocation(String id) {
        Boss boss = getBoss(id);
        if (boss == null) {
            logger.warning("Harmonogram próbował przywołać nieistniejącego bossa: " + id);
            return;
        }

        File bossFile = new File(plugin.getDataFolder(), "bosses/" + id + ".yml");
        if (!bossFile.exists()) return;

        final YamlConfigurationLoader loader = YamlConfigurationLoader.builder().file(bossFile).build();
        try {
            ConfigurationNode rootNode = loader.load();
            List<String> locations = rootNode.node("spawn-locations").getList(String.class);

            if (locations == null || locations.isEmpty()) {
                logger.warning("Boss " + id + " nie ma zdefiniowanych lokalizacji spawnu ('spawn-locations') dla harmonogramu.");
                return;
            }

            String randomLocationString = locations.get(ThreadLocalRandom.current().nextInt(locations.size()));
            String[] parts = randomLocationString.split(",");

            World world = Bukkit.getWorld(parts[0].trim());
            double x = Double.parseDouble(parts[1].trim());
            double y = Double.parseDouble(parts[2].trim());
            double z = Double.parseDouble(parts[3].trim());

            if (world != null) {
                spawnBoss(boss, new Location(world, x, y, z));
            } else {
                logger.warning("Świat '" + parts[0] + "' dla bossa " + id + " nie istnieje!");
            }
        } catch (Exception e) {
            logger.severe("Błąd podczas wczytywania lokalizacji dla bossa " + id);
            e.printStackTrace();
        }
    }

    public void removeActiveBoss(UUID uuid) {
        BossController controller = activeBosses.remove(uuid);
        if (controller != null) {
            controller.cleanup();
        }
    }

    public BossController getActiveBoss(UUID uuid) {
        return activeBosses.get(uuid);
    }

    public Boss getBoss(String id) {
        return registeredBosses.get(id.toLowerCase());
    }

    public Map<String, Boss> getRegisteredBosses() {
        return Collections.unmodifiableMap(registeredBosses);
    }

    public Collection<BossController> getActiveBosses() {
        return Collections.unmodifiableCollection(activeBosses.values());
    }
}