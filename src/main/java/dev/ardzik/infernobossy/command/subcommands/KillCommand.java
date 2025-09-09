package dev.ardzik.infernobossy.command.subcommands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.Subcommand;
import dev.ardzik.infernobossy.BossPlugin;
import dev.ardzik.infernobossy.boss.BossController;
import dev.ardzik.infernobossy.config.Messages;
import dev.ardzik.infernobossy.utility.ChatUtil;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.Collection;

@CommandAlias("iboss|ib|infernobossy")
public class KillCommand extends BaseCommand {

    private final BossPlugin plugin = BossPlugin.getInstance();

    @Subcommand("kill")
    @CommandPermission("infernobossy.admin.kill")
    @Description("Zabija bossa, na którego patrzysz.")
    public void onKill(Player player) {
        Messages messages = plugin.getConfigManager().getMessages();

        Entity targetEntity = player.getTargetEntity(20);

        if (targetEntity != null && targetEntity.getPersistentDataContainer().has(BossPlugin.BOSS_KEY, PersistentDataType.STRING)) {
            BossController controller = plugin.getBossManager().getActiveBoss(targetEntity.getUniqueId());
            if (controller != null) {
                ((LivingEntity) targetEntity).setHealth(0.0);
                String message = messages.commands().kill().success()
                        .replace("{bossName}", ChatUtil.color(controller.getBossData().displayName()));
                ChatUtil.sendMessage(player, message);
                return;
            }
        }

        ChatUtil.sendMessage(player, messages.commands().kill().failNoBossFound());
    }

    @Subcommand("killall")
    @CommandPermission("infernobossy.admin.killall")
    @Description("Zabija wszystkie aktywne bossy na serwerze.")
    public void onKillAll(CommandSender sender) {
        Collection<BossController> activeBosses = plugin.getBossManager().getActiveBosses();
        int count = activeBosses.size();

        new ArrayList<>(activeBosses).forEach(controller ->
                controller.getEntity().setHealth(0.0)
        );

        String message = plugin.getConfigManager().getMessages().commands().kill().killallSuccess()
                .replace("{count}", String.valueOf(count));
        ChatUtil.sendMessage(sender, message);
    }
}