package dev.ardzik.infernobossy.manager;

import dev.ardzik.infernobossy.BossPlugin;
import dev.ardzik.infernobossy.utility.SchedulerUtil;
import dev.ardzik.infernobossy.utility.TimeUtil;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import java.io.File;
import java.lang.reflect.Method;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Logger;

public class ScheduleManager {
    private final BossPlugin plugin;
    private final Logger logger;
    private final BossManager bossManager;
    private final ZoneId zoneId;
    private final Map<String, Object> scheduledTasks = new HashMap<>();
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    public ScheduleManager(BossPlugin plugin, BossManager bossManager) {
        this.plugin = plugin;
        this.logger = plugin.getLogger();
        this.bossManager = bossManager;
        this.zoneId = ZoneId.of(plugin.getConfigManager().getSettings().timezone());
    }

    public void scheduleAllBossSpawns() {
        cancelAllTasks();
        logger.info("Planowanie automatycznego spawnu bossów dla strefy czasowej: " + zoneId.getId());
        File bossesFolder = new File(plugin.getDataFolder(), "bosses");
        if (bossesFolder.listFiles() == null) return;

        for (File file : Objects.requireNonNull(bossesFolder.listFiles((dir, name) -> name.endsWith(".yml")))) {
            final YamlConfigurationLoader loader = YamlConfigurationLoader.builder().file(file).build();
            try {
                ConfigurationNode rootNode = loader.load();
                String bossId = rootNode.node("id").getString();
                if (bossId == null) continue;

                ConfigurationNode scheduleNode = rootNode.node("spawn-schedule");
                if (scheduleNode.virtual()) continue;

                String type = scheduleNode.node("type").getString("").toUpperCase();
                if ("TIMED_LIST".equals(type)) {
                    List<String> entries = scheduleNode.node("entries").getList(String.class, List.of());
                    for (String entry : entries) {
                        scheduleTimedListEntry(bossId, entry);
                    }
                }
            } catch (Exception e) {
                logger.severe("Błąd podczas parsowania harmonogramu dla pliku " + file.getName());
            }
        }
    }

    public void cancelAllTasks() {
        scheduledTasks.values().forEach(task -> {
            try {
                Method cancelMethod = task.getClass().getMethod("cancel");
                cancelMethod.setAccessible(true);
                cancelMethod.invoke(task);
            } catch (Exception ignored) {}
        });
        scheduledTasks.clear();
        logger.info("Anulowano wszystkie zaplanowane spawny bossów.");
    }

    private void scheduleTimedListEntry(String bossId, String entry) {
        ZonedDateTime now = ZonedDateTime.now(zoneId);
        ZonedDateTime nextSpawnTime;
        boolean isRecurring;

        try {
            LocalDateTime ldt = LocalDateTime.parse(entry, dateFormatter);
            nextSpawnTime = ldt.atZone(zoneId);
            isRecurring = false;
        } catch (DateTimeParseException e1) {
            try {
                LocalTime lt = LocalTime.parse(entry, timeFormatter);
                nextSpawnTime = now.with(lt);
                isRecurring = true;
                if (now.isAfter(nextSpawnTime)) {
                    nextSpawnTime = nextSpawnTime.plusDays(1);
                }
            } catch (DateTimeParseException e2) {
                logger.warning("Nieprawidłowy format daty/czasu w harmonogramie dla bossa '" + bossId + "': " + entry);
                return;
            }
        }

        if (now.isAfter(nextSpawnTime) && !isRecurring) {
            return;
        }

        long delayTicks = ChronoUnit.MILLIS.between(now, nextSpawnTime) / 50;
        String scheduleId = bossId + "-" + entry;

        logger.info("[Harmonogram] Boss '" + bossId + "' pojawi się o " + nextSpawnTime.toLocalDateTime());

        // POPRAWKA: Tworzymy finalne referencje do zmiennych używanych w lambdzie
        final String finalBossId = bossId;
        final String finalEntry = entry;
        final boolean finalIsRecurring = isRecurring;

        Object task = SchedulerUtil.runGlobalTaskLater(plugin, () -> {
            bossManager.spawnBossAtRandomLocation(finalBossId);
            if (finalIsRecurring) {
                scheduleTimedListEntry(finalBossId, finalEntry);
            }
        }, delayTicks);

        if(task != null) {
            scheduledTasks.put(scheduleId, task);
        }
    }
}