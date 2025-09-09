package dev.ardzik.infernobossy.boss.skill.impl;

import dev.ardzik.infernobossy.boss.BossController;
import dev.ardzik.infernobossy.boss.skill.Skill;
import dev.ardzik.infernobossy.utility.TimeUtil;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.spongepowered.configurate.ConfigurationNode;
import org.bukkit.entity.LivingEntity;

public class AoeEffectSkill extends Skill {
    public AoeEffectSkill(ConfigurationNode config) { super(config); }

    @Override
    public void execute(BossController controller, LivingEntity target) {
        ConfigurationNode actionNode = getConfig().node("action");
        double radius = actionNode.node("radius").getDouble(10);
        PotionEffectType effectType = PotionEffectType.getByName(actionNode.node("effect").getString("SLOW"));
        int duration = (int) (TimeUtil.parseTime(actionNode.node("duration").getString("5s")) / 50); // Konwersja na ticki
        int power = actionNode.node("power").getInt(1) - 1;

        if (effectType == null) return;

        controller.getEntity().getNearbyEntities(radius, radius, radius).stream()
                .filter(e -> e instanceof Player)
                .forEach(p -> ((Player) p).addPotionEffect(new PotionEffect(effectType, duration, power)));
    }
}