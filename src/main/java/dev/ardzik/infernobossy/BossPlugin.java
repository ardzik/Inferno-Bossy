package dev.ardzik.infernobossy;

import co.aikar.commands.PaperCommandManager;
import dev.ardzik.infernobossy.command.CommandManager;
import dev.ardzik.infernobossy.config.ConfigManager;
import dev.ardzik.infernobossy.integration.PlaceholderAPIExpansion;
import dev.ardzik.infernobossy.integration.VaultIntegration;
import dev.ardzik.infernobossy.listener.BossListener;
import dev.ardzik.infernobossy.manager.BossManager;
import dev.ardzik.infernobossy.manager.ScheduleManager;
import dev.ardzik.infernobossy.manager.SkillManager;
import dev.ardzik.infernobossy.utility.ChatUtil;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

public final class BossPlugin extends JavaPlugin {
    public static NamespacedKey BOSS_KEY;
    public static NamespacedKey MISSILE_KEY;
    private static BossPlugin instance;

    private ConfigManager configManager;
    private SkillManager skillManager;
    private BossManager bossManager;
    private CommandManager commandManager;
    private VaultIntegration vaultIntegration;
    private ScheduleManager scheduleManager;

    @Override
    public void onEnable() {
        instance = this;
        BOSS_KEY = new NamespacedKey(this, "boss_id");
        MISSILE_KEY = new NamespacedKey(this, "missile_mob");

        this.configManager = new ConfigManager(this);
        this.skillManager = new SkillManager(this);

        configManager.loadAndSetup();

        this.bossManager = new BossManager(this, configManager, skillManager);
        this.commandManager = new CommandManager(this);
        this.vaultIntegration = new VaultIntegration();

        bossManager.loadBosses();

        this.scheduleManager = new ScheduleManager(this, bossManager);
        scheduleManager.scheduleAllBossSpawns();

        commandManager.registerCommands();
        registerListeners();

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new PlaceholderAPIExpansion(this).register();
        }

        sendStartupMessage();
    }

    public void reload() {
        configManager.loadAndSetup(); // Wczytuje config.yml i messages.yml
        bossManager.loadBosses(); // Wczytuje definicje bossów
        scheduleManager.scheduleAllBossSpawns(); // Anuluje stare i tworzy nowe harmonogramy
    }

    @Override
    public void onDisable() {
        if(scheduleManager != null) {
            scheduleManager.cancelAllTasks();
        }
        getLogger().info("Inferno-Bossy has been disabled.");
    }

    private void sendStartupMessage() {
        String version = getDescription().getVersion();
        getServer().getConsoleSender().sendMessage(ChatUtil.color("&8&m----------------------------------"));
        getServer().getConsoleSender().sendMessage(ChatUtil.color("      &c&lInferno&4&l-Bossy"));
        getServer().getConsoleSender().sendMessage(ChatUtil.color("  &7Wersja: &f" + version));
        getServer().getConsoleSender().sendMessage(ChatUtil.color("  &7Autor: &fArdzik"));
        getServer().getConsoleSender().sendMessage(ChatUtil.color("  &7Status: &aWłączono Pomyślnie!"));
        getServer().getConsoleSender().sendMessage(ChatUtil.color("&8&m----------------------------------"));
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new BossListener(bossManager, vaultIntegration), this);
    }

    public static BossPlugin getInstance() { return instance; }
    public ConfigManager getConfigManager() { return configManager; }
    public BossManager getBossManager() { return bossManager; }
    public VaultIntegration getVaultIntegration() { return vaultIntegration; }
}