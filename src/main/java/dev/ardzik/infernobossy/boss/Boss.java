package dev.ardzik.infernobossy.boss;

import dev.ardzik.infernobossy.boss.loot.LootTable;
import dev.ardzik.infernobossy.boss.skill.Skill;
import org.bukkit.entity.EntityType;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import java.util.ArrayList;
import java.util.List;

@ConfigSerializable
public final class Boss {
    @Setting("id") private String id;
    @Setting("display-name") private String displayName;
    @Setting("entity-type") private EntityType entityType;
    @Setting("stats") private Stats stats;
    @Setting("loot-table") private LootTable lootTable;
    @Setting("boss-bar") private BossBarSettings bossBar;

    private List<Skill> skills = new ArrayList<>();

    public String id() { return id; }
    public String displayName() { return displayName; }
    public EntityType entityType() { return entityType; }
    public Stats stats() { return stats; }
    public LootTable lootTable() { return lootTable; }
    public BossBarSettings bossBar() { return bossBar; }
    public List<Skill> skills() { return skills; }
    public void setSkills(List<Skill> skills) { this.skills = skills; }

    @ConfigSerializable
    public record Stats(
            @Setting("health") double health,
            @Setting("damage") double damage,
            @Setting("speed") double speed
    ) {}

    @ConfigSerializable
    public record BossBarSettings(
            @Setting("title") String title,
            @Setting("color") String color,
            @Setting("style") String style
    ) {
        public BossBarSettings() { this("{bossName} &c[{hp}/{maxHp} HP]", "RED", "SOLID"); }
    }
}