package dev.ardzik.infernobossy.command.subcommands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.*;
import dev.ardzik.infernobossy.BossPlugin;
import dev.ardzik.infernobossy.config.Messages;
import dev.ardzik.infernobossy.utility.ChatUtil;
import org.bukkit.command.CommandSender;

@CommandAlias("iboss|ib|infernobossy")
public class ReloadCommand extends BaseCommand {

    private final BossPlugin plugin = BossPlugin.getInstance();

    @Subcommand("reload")
    @CommandPermission("infernobossy.admin.reload")
    @Description("Przeładowuje całą konfigurację pluginu Inferno-Bossy.")
    public void onExecute(CommandSender sender) {
        Messages messages = plugin.getConfigManager().getMessages();
        try {
            plugin.reload();
            ChatUtil.sendMessage(sender, messages.commands().reloadSuccess());
        } catch (Exception e) {
            plugin.getLogger().severe("Błąd podczas przeładowywania pluginu!");
            e.printStackTrace();
            ChatUtil.sendMessage(sender, messages.commands().reloadFail());
        }
    }
}