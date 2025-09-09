package dev.ardzik.infernobossy.boss.skill.impl;

import dev.ardzik.infernobossy.BossPlugin;
import dev.ardzik.infernobossy.boss.BossController;
import dev.ardzik.infernobossy.boss.skill.Skill;
import dev.ardzik.infernobossy.utility.ChatUtil;
import dev.ardzik.infernobossy.utility.SchedulerUtil;
import dev.ardzik.infernobossy.utility.TimeUtil;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;
import org.spongepowered.configurate.ConfigurationNode;

public class HomingSoulSkill extends Skill {

    public HomingSoulSkill(ConfigurationNode config) { super(config); }

    @Override
    public void execute(BossController controller, LivingEntity target) {
        if (target == null) return;
        new HomingSoulRunnable(controller, target, getConfig().node("action")).runTask();
    }

    private static class HomingSoulRunnable implements Runnable {
        private final BossController controller;
        private final LivingEntity bossEntity;
        private final LivingEntity target;
        private final ConfigurationNode actionNode;
        private final long maxTicks;
        private long ticksLived = 0;
        private final Mob missile;

        public HomingSoulRunnable(BossController controller, LivingEntity target, ConfigurationNode actionNode) {
            this.controller = controller;
            this.bossEntity = controller.getEntity();
            this.target = target;
            this.actionNode = actionNode;
            this.maxTicks = TimeUtil.parseTime(actionNode.node("duration").getString("6s")) / 50;

            EntityType mobType;
            try {
                mobType = EntityType.valueOf(actionNode.node("missile-mob-type").getString("VEX").toUpperCase());
            } catch (Exception e) { mobType = EntityType.VEX; }

            this.missile = (Mob) bossEntity.getWorld().spawnEntity(bossEntity.getEyeLocation(), mobType);
            this.missile.getPersistentDataContainer().set(BossPlugin.MISSILE_KEY, PersistentDataType.STRING, "homing_soul");

            String missileName = actionNode.node("missile-name").getString("");
            if (!missileName.isEmpty()) {
                missile.setCustomName(ChatUtil.color(missileName));
                missile.setCustomNameVisible(true);
            }
            missile.setInvulnerable(true);
            missile.setTarget(target); // Ustawiamy cel dla AI

            bossEntity.getWorld().playSound(bossEntity.getLocation(), Sound.ENTITY_EVOKER_CAST_SPELL, 1.5F, 1.2F);
        }

        public void runTask() {
            SchedulerUtil.runEntityTaskLater(BossPlugin.getInstance(), missile, this, 1L);
        }

        @Override
        public void run() {
            if (!missile.isValid() || missile.isDead() || !target.isValid() || ticksLived >= maxTicks) {
                handleImpact(missile.getLocation());
                missile.remove();
                return;
            }

            double speed = actionNode.node("speed").getDouble(0.7);
            Vector direction = target.getEyeLocation().toVector().subtract(missile.getEyeLocation().toVector()).normalize();
            missile.setVelocity(direction.multiply(speed));

            Particle trailParticle = Particle.valueOf(actionNode.node("trail-particle").getString("SOUL_FIRE_FLAME").toUpperCase());
            missile.getWorld().spawnParticle(trailParticle, missile.getLocation(), 1, 0, 0, 0, 0);

            if (missile.getBoundingBox().overlaps(target.getBoundingBox())) {
                handleImpact(missile.getLocation());
                missile.remove();
                return;
            }

            ticksLived++;
            runTask();
        }

        private void handleImpact(Location impactLocation) {
            Particle impactParticle = Particle.valueOf(actionNode.node("impact-particle").getString("SOUL").toUpperCase());
            Sound impactSound = Sound.valueOf(actionNode.node("impact-sound").getString("ENTITY_GENERIC_EXPLODE").toUpperCase());

            impactLocation.getWorld().spawnParticle(impactParticle, impactLocation, 50, 1, 1, 1, 0.1);
            impactLocation.getWorld().playSound(impactLocation, impactSound, 1.0F, 1.0F);

            double impactDamage = actionNode.node("impact-damage").getDouble(12.0);
            double impactRadius = actionNode.node("impact-radius").getDouble(3.0);

            impactLocation.getWorld().getNearbyEntities(impactLocation, impactRadius, impactRadius, impactRadius).stream()
                    .filter(e -> e instanceof Player)
                    .forEach(e -> ((Player) e).damage(impactDamage, bossEntity)); // Standardowe, "ustabilizowane" obrażenia
        }
    }
}