package dev.ardzik.infernobossy.boss.skill.impl;

import dev.ardzik.infernobossy.boss.BossController;
import dev.ardzik.infernobossy.boss.skill.Skill;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.spongepowered.configurate.ConfigurationNode;

public class KnockbackSkill extends Skill {
    public KnockbackSkill(ConfigurationNode config) { super(config); }

    @Override
    public void execute(BossController controller, LivingEntity target) {
        if (target == null) return; // Ta umiejętność wymaga celu

        double strength = getConfig().node("action", "strength").getDouble(2.0);
        Vector direction = target.getLocation().toVector().subtract(controller.getEntity().getLocation().toVector()).normalize();
        direction.setY(0.5); // Lekkie podbicie w górę
        target.setVelocity(direction.multiply(strength));
    }
}