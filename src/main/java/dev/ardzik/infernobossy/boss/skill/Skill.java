package dev.ardzik.infernobossy.boss.skill;

import dev.ardzik.infernobossy.boss.BossController;
import org.bukkit.entity.LivingEntity;
import org.spongepowered.configurate.ConfigurationNode;

public abstract class Skill {
    private final ConfigurationNode config;

    public Skill(ConfigurationNode config) {
        this.config = config;
    }

    public abstract void execute(BossController controller, LivingEntity target);

    public ConfigurationNode getConfig() {
        return this.config;
    }
}