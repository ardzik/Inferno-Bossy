package dev.ardzik.infernobossy.utility;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public final class ChatUtil {

    private ChatUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    /**
     * Tłumaczy kody kolorów '&' w podanym tekście.
     * @param text Tekst do przetworzenia.
     * @return Sformatowany tekst.
     */
    public static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    /**
     * Konwertuje sformatowany tekst na komponent Paper Adventure.
     * @param text Sformatowany tekst (po użyciu metody color()).
     * @return Komponent gotowy do wysłania.
     */
    public static Component format(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }

    /**
     * Wysyła sformatowaną wiadomość do gracza lub konsoli.
     * @param sender Odbiorca wiadomości.
     * @param message Wiadomość do wysłania (z obsługą kodów '&').
     */
    public static void sendMessage(CommandSender sender, String message) {
        if (message == null || message.isEmpty()) {
            return;
        }
        sender.sendMessage(format(message));
    }
}