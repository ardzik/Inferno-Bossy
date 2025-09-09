package dev.ardzik.infernobossy.boss;

import dev.ardzik.infernobossy.BossPlugin;
import dev.ardzik.infernobossy.boss.skill.Skill;
import dev.ardzik.infernobossy.boss.skill.SkillTrigger;
import dev.ardzik.infernobossy.utility.ChatUtil;
import dev.ardzik.infernobossy.utility.SchedulerUtil;
import dev.ardzik.infernobossy.utility.TimeUtil;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.spongepowered.configurate.ConfigurationNode;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class BossController {
    private final Boss bossData;
    private final List<Skill> skills;
    private final LivingEntity entity;
    private final BossBar bossBar;
    private boolean isTicking = false;
    private final Map<Skill, Long> skillCooldowns = new HashMap<>();
    private final Set<Skill> oneTimeSkillsUsed = new HashSet<>();

    public BossController(Boss bossData, List<Skill> skills, LivingEntity entity) {
        this.bossData = bossData;
        this.skills = skills;
        this.entity = entity;

        BarColor color = BarColor.RED;
        BarStyle style = BarStyle.SOLID;
        if (bossData.bossBar() != null) {
            try { color = BarColor.valueOf(bossData.bossBar().color().toUpperCase()); } catch (Exception ignored) {}
            try { style = BarStyle.valueOf(bossData.bossBar().style().toUpperCase()); } catch (Exception ignored) {}
        }

        this.bossBar = Bukkit.createBossBar(ChatUtil.color(bossData.displayName()), color, style);
    }

    public void startTicking() {
        if (isTicking) return;
        this.isTicking = true;
        tick();
    }

    private void tick() {
        if (!isTicking || !entity.isValid() || entity.isDead()) {
            cleanup();
            BossPlugin.getInstance().getBossManager().removeActiveBoss(entity.getUniqueId());
            return;
        }

        checkSkillTriggers(null, SkillTrigger.ON_TIMER);
        checkSkillTriggers(null, SkillTrigger.ON_HEALTH_BELOW);
        updateHealth();
        updateViewerVisibility();
        updateBossBarTitle();

        SchedulerUtil.runEntityTaskLater(BossPlugin.getInstance(), this.entity, this::tick, 20L);
    }

    private void updateBossBarTitle() {
        if (bossData.bossBar() == null || bossData.bossBar().title() == null) return;

        String title = bossData.bossBar().title()
                .replace("{bossName}", bossData.displayName())
                .replace("{hp}", String.format("%.0f", entity.getHealth()))
                .replace("{maxHp}", String.format("%.0f", entity.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()));

        double percentage = (entity.getHealth() / entity.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue()) * 100;
        title = title.replace("{percentHp}", String.format("%.1f", percentage));

        Player firstViewer = bossBar.getPlayers().isEmpty() ? null : bossBar.getPlayers().get(0);
        if (firstViewer != null && Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            title = PlaceholderAPI.setPlaceholders(firstViewer, title);
        }

        bossBar.setTitle(ChatUtil.color(title));
    }

    private void checkSkillTriggers(LivingEntity target, SkillTrigger eventTrigger) {
        long currentTime = System.currentTimeMillis();
        for (Skill skill : this.skills) {
            ConfigurationNode triggerNode = skill.getConfig().node("trigger");
            String triggerTypeName = triggerNode.node("type").getString("");
            if (triggerTypeName.isEmpty()) continue;

            SkillTrigger trigger;
            try {
                trigger = SkillTrigger.valueOf(triggerTypeName.toUpperCase());
            } catch (IllegalArgumentException e) {
                continue;
            }

            if (trigger != eventTrigger) continue;

            switch (trigger) {
                case ON_TIMER -> {
                    long period = TimeUtil.parseTime(triggerNode.node("period").getString("10s"));
                    long lastUsed = skillCooldowns.getOrDefault(skill, 0L);
                    if (currentTime - lastUsed >= period) {
                        skill.execute(this, determineTarget(skill));
                        skillCooldowns.put(skill, currentTime);
                    }
                }
                case ON_HEALTH_BELOW -> {
                    if (!oneTimeSkillsUsed.contains(skill)) {
                        double healthPercent = entity.getHealth() / entity.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
                        if (healthPercent <= triggerNode.node("level").getDouble(0.5)) {
                            skill.execute(this, determineTarget(skill));
                            oneTimeSkillsUsed.add(skill);
                        }
                    }
                }
                case ON_DEAL_DAMAGE, ON_TAKE_DAMAGE -> {
                    if (target != null) {
                        double chance = triggerNode.node("chance").getDouble(100.0);
                        if (ThreadLocalRandom.current().nextDouble(0, 100) <= chance) {
                            skill.execute(this, target);
                        }
                    }
                }
            }
        }
    }

    public void handleDamageDealt(LivingEntity target) {
        checkSkillTriggers(target, SkillTrigger.ON_DEAL_DAMAGE);
    }

    public void handleDamageTaken(LivingEntity attacker) {
        checkSkillTriggers(attacker, SkillTrigger.ON_TAKE_DAMAGE);
    }

    private LivingEntity determineTarget(Skill skill) {
        String targetType = skill.getConfig().node("action", "target").getString("NEAREST_PLAYER");
        if ("NEAREST_PLAYER".equalsIgnoreCase(targetType)) {
            return entity.getNearbyEntities(32, 32, 32).stream()
                    .filter(e -> e instanceof Player && !e.isDead())
                    .map(e -> (Player) e)
                    .min(Comparator.comparingDouble(e -> e.getLocation().distanceSquared(entity.getLocation())))
                    .orElse(null);
        }
        return null;
    }

    public void updateHealth() {
        double health = entity.getHealth();
        double maxHealth = entity.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
        bossBar.setProgress(Math.max(0.0, Math.min(1.0, health / maxHealth)));
    }

    private void updateViewerVisibility() {
        Set<Player> playersInRange = new HashSet<>();
        for (Entity nearbyEntity : entity.getNearbyEntities(40, 40, 40)) {
            if (nearbyEntity instanceof Player) {
                playersInRange.add((Player) nearbyEntity);
            }
        }
        Set<Player> playersOnBar = new HashSet<>(bossBar.getPlayers());
        Set<Player> playersToRemove = new HashSet<>(playersOnBar);
        playersToRemove.removeAll(playersInRange);
        playersToRemove.forEach(bossBar::removePlayer);
        for (Player player : playersInRange) {
            if (!playersOnBar.contains(player)) {
                bossBar.addPlayer(player);
            }
        }
    }

    public void cleanup() {
        this.isTicking = false;
        if (this.bossBar != null) {
            this.bossBar.removeAll();
        }
    }

    public LivingEntity getEntity() { return entity; }
    public Boss getBossData() { return bossData; }
}