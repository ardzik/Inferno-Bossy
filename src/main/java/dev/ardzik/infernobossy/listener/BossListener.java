package dev.ardzik.infernobossy.listener;

import dev.ardzik.infernobossy.BossPlugin;
import dev.ardzik.infernobossy.boss.BossController;
import dev.ardzik.infernobossy.boss.loot.LootItem;
import dev.ardzik.infernobossy.boss.loot.LootTable;
import dev.ardzik.infernobossy.integration.VaultIntegration;
import dev.ardzik.infernobossy.manager.BossManager;
import dev.ardzik.infernobossy.utility.RandomUtil;
import dev.ardzik.infernobossy.utility.SchedulerUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.concurrent.ThreadLocalRandom;

public class BossListener implements Listener {

    private final BossManager bossManager;
    private final VaultIntegration vaultIntegration;

    public BossListener(BossManager bossManager, VaultIntegration vaultIntegration) {
        this.bossManager = bossManager;
        this.vaultIntegration = vaultIntegration;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBossTakesDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof LivingEntity damagedEntity)) return;

        if (!damagedEntity.getPersistentDataContainer().has(BossPlugin.BOSS_KEY, PersistentDataType.STRING)) {
            return;
        }

        BossController controller = bossManager.getActiveBoss(damagedEntity.getUniqueId());
        if (controller == null) return;

        switch (event.getCause()) {
            case FALL, DROWNING, SUFFOCATION, FIRE_TICK, LAVA, CRAMMING, FREEZE -> {
                event.setCancelled(true);
                return;
            }
        }

        if (event instanceof EntityDamageByEntityEvent damageByEntityEvent) {
            if (damageByEntityEvent.getDamager() instanceof LivingEntity attacker) {
                controller.handleDamageTaken(attacker);
            }
        }

        SchedulerUtil.runEntityTaskLater(BossPlugin.getInstance(), damagedEntity, controller::updateHealth, 1L);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBossDealsDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof LivingEntity damager) || !(event.getEntity() instanceof LivingEntity target)) return;

        if (damager.getPersistentDataContainer().has(BossPlugin.MISSILE_KEY, PersistentDataType.STRING)) {
            event.setCancelled(true);
            return;
        }

        if (!damager.getPersistentDataContainer().has(BossPlugin.BOSS_KEY, PersistentDataType.STRING)) return;

        BossController controller = bossManager.getActiveBoss(damager.getUniqueId());
        if (controller != null) {
            event.setDamage(controller.getBossData().stats().damage());
            controller.handleDamageDealt(target);
        }
    }

    @EventHandler
    public void onBossDeath(EntityDeathEvent event) {
        LivingEntity deadEntity = event.getEntity();
        if (!deadEntity.getPersistentDataContainer().has(BossPlugin.BOSS_KEY, PersistentDataType.STRING)) {
            return;
        }

        BossController controller = bossManager.getActiveBoss(deadEntity.getUniqueId());
        if (controller == null) return;

        event.getDrops().clear();
        event.setDroppedExp(0);

        bossManager.removeActiveBoss(deadEntity.getUniqueId());

        LootTable lootTable = controller.getBossData().lootTable();
        if (lootTable == null) return;

        Player killer = deadEntity.getKiller();
        Location location = deadEntity.getLocation();

        for (LootItem lootItem : lootTable.items()) {
            double randomChance = ThreadLocalRandom.current().nextDouble(0, 100.0);
            if (randomChance <= lootItem.chance()) {
                int amount = RandomUtil.getIntFromRange(lootItem.amount());
                if (amount > 0) {
                    location.getWorld().dropItemNaturally(location, new ItemStack(lootItem.item(), amount));
                }
            }
        }

        if (killer != null) {
            int levels = lootTable.exp();
            if (levels > 0) {
                killer.giveExpLevels(levels);
            }

            vaultIntegration.giveMoney(killer, lootTable.money());

            for (String command : lootTable.commands()) {
                String formattedCommand = command.replace("{player}", killer.getName());
                SchedulerUtil.runGlobalTask(BossPlugin.getInstance(), () ->
                        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), formattedCommand)
                );
            }
        }
    }
}