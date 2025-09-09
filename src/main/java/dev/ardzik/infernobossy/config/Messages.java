package dev.ardzik.infernobossy.config;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@ConfigSerializable
public record Messages(
        @Setting("commands") CommandMessages commands
) {
    public Messages() { this(new CommandMessages()); }

    @ConfigSerializable
    public record CommandMessages(
            @Setting("no-permission") String noPermission,
            @Setting("reload-success") String reloadSuccess,
            @Setting("reload-fail") String reloadFail,
            @Setting("spawn") SpawnMessages spawn,
            @Setting("kill") KillMessages kill // <-- NOWA SEKCJA
    ) {
        public CommandMessages() {
            this("&cNie masz uprawnień.",
                    "&aKonfiguracja została pomyślnie przeładowana.",
                    "&cWystąpił błąd podczas przeładowywania konfiguracji.",
                    new SpawnMessages(),
                    new KillMessages()); // <-- NOWA SEKCJA
        }
    }

    @ConfigSerializable
    public record SpawnMessages(
            @Setting("success") String success,
            @Setting("fail-no-boss") String failNoBoss,
            @Setting("player-only") String playerOnly
    ) {
        public SpawnMessages() {
            this("&aPrzywołano bossa: &e{bossId}",
                    "&cNie znaleziono bossa o ID: &e{bossId}",
                    "&cMusisz być graczem, aby użyć tej komendy bez podawania lokacji.");
        }
    }

    @ConfigSerializable
    public record KillMessages( // <-- NOWA SEKCJA
                                 @Setting("success") String success,
                                @Setting("fail-no-boss-found") String failNoBossFound,
                                @Setting("killall-success") String killallSuccess
    ) {
        public KillMessages() {
            this("&aPomyślnie zabito bossa: {bossName}",
                    "&cNie patrzysz na żadnego bossa lub jest on zbyt daleko.",
                    "&aZabito &e{count} &abossów.");
        }
    }
}