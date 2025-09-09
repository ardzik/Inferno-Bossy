package dev.ardzik.infernobossy.integration;

import dev.ardzik.infernobossy.BossPlugin;
import dev.ardzik.infernobossy.boss.BossController;
import dev.ardzik.infernobossy.utility.ChatUtil;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.Optional;

public class PlaceholderAPIExpansion extends PlaceholderExpansion {

    private final BossPlugin plugin;

    public PlaceholderAPIExpansion(BossPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        // Nazwa, której będziemy używać w placeholderach, np. %infernobossy_...%
        return "infernobossy";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Ardzik";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true; // Utrzymuje expansion zarejestrowane po /papi reload
    }

    /**
     * Główna metoda, która zwraca wartość dla danego placeholderu.
     * @param player Gracz, dla którego jest parsowany placeholder.
     * @param params Tekst po znaku '_' w placeholderze (np. dla %infernobossy_active_count%, params to "active_count").
     * @return Sformatowana wartość do wyświetlenia.
     */
    @Override
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (player == null) {
            return "";
        }

        return switch (params.toLowerCase()) {
            // Zwraca liczbę aktywnych bossów na serwerze
            case "active_count" -> String.valueOf(plugin.getBossManager().getActiveBosses().size());

            // Placeholdery dla najbliższego bossa
            case "nearest_name" -> getNearestBoss(player).map(c -> ChatUtil.color(c.getBossData().displayName())).orElse("Brak");
            case "nearest_hp" -> getNearestBoss(player).map(c -> String.format("%.0f", c.getEntity().getHealth())).orElse("0");
            case "nearest_hp_max" -> getNearestBoss(player).map(c -> String.format("%.0f", c.getEntity().getAttribute(org.bukkit.attribute.Attribute.GENERIC_MAX_HEALTH).getValue())).orElse("0");

            default -> null; // Zwracamy null, jeśli placeholder nie zostanie rozpoznany
        };
    }

    /**
     * Metoda pomocnicza do znalezienia najbliższego aktywnego bossa.
     * @param player Gracz, względem którego szukamy.
     * @return Optional z kontrolerem najbliższego bossa.
     */
    private Optional<BossController> getNearestBoss(Player player) {
        return plugin.getBossManager().getActiveBosses().stream()
                .filter(c -> c.getEntity().getWorld().equals(player.getWorld()))
                .min(Comparator.comparingDouble(c -> c.getEntity().getLocation().distanceSquared(player.getLocation())));
    }
}