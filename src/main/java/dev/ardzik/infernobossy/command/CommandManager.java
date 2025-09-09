package dev.ardzik.infernobossy.command;

import co.aikar.commands.PaperCommandManager;
import dev.ardzik.infernobossy.BossPlugin;
import dev.ardzik.infernobossy.command.subcommands.KillCommand; // <-- NOWY IMPORT
import dev.ardzik.infernobossy.command.subcommands.ReloadCommand;
import dev.ardzik.infernobossy.command.subcommands.SpawnCommand;

public class CommandManager {

    private final PaperCommandManager acfManager;
    private final BossPlugin plugin;

    public CommandManager(BossPlugin plugin) {
        this.plugin = plugin;
        this.acfManager = new PaperCommandManager(plugin);
    }

    public void registerCommands() {
        acfManager.getCommandCompletions().registerAsyncCompletion("@bossIds", c ->
                plugin.getBossManager().getRegisteredBosses().keySet()
        );

        // Rejestrujemy każdą klasę komendy osobno
        acfManager.registerCommand(new ReloadCommand());
        acfManager.registerCommand(new SpawnCommand());
        acfManager.registerCommand(new KillCommand()); // <-- REJESTRACJA NOWEJ KLASY
    }
}