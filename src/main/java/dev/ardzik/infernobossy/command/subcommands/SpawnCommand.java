package dev.ardzik.infernobossy.command.subcommands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import dev.ardzik.infernobossy.BossPlugin;
import dev.ardzik.infernobossy.boss.Boss;
import dev.ardzik.infernobossy.config.Messages;
import dev.ardzik.infernobossy.utility.ChatUtil;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

@CommandAlias("iboss|ib|infernobossy") // Ta klasa również jest częścią /iboss
public class SpawnCommand extends BaseCommand {

    private final BossPlugin plugin = BossPlugin.getInstance();

    @Subcommand("spawn")
    @CommandPermission("infernobossy.admin.spawn")
    @Description("Przywołuje bossa w świecie gry.")
    @CommandCompletion("@bossIds") // Mówi ACF, aby tutaj użył listy ID bossów jako podpowiedzi
    @Syntax("<id_bossa> [lokacja]")
    public void onExecute(CommandSender sender, @Name("id_bossa") String bossId, @Optional Location location) {
        Messages messages = plugin.getConfigManager().getMessages();
        Boss boss = plugin.getBossManager().getBoss(bossId);

        if (boss == null) {
            String formattedMessage = messages.commands().spawn().failNoBoss().replace("{bossId}", bossId);
            ChatUtil.sendMessage(sender, formattedMessage);
            return;
        }

        Location spawnLocation = location;
        if (spawnLocation == null) {
            if (sender instanceof Player player) {
                spawnLocation = player.getLocation();
            } else {
                ChatUtil.sendMessage(sender, messages.commands().spawn().playerOnly());
                return;
            }
        }

        plugin.getBossManager().spawnBoss(boss, spawnLocation);
        String formattedMessage = messages.commands().spawn().success().replace("{bossId}", boss.id());
        ChatUtil.sendMessage(sender, formattedMessage);
    }
}