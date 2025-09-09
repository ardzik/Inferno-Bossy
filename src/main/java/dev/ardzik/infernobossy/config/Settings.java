package dev.ardzik.infernobossy.config;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@ConfigSerializable
public record Settings(
        @Setting("timezone") String timezone,
        @Setting("language") String language,
        @Setting("plugin-prefix") String pluginPrefix
) {
    public Settings() {
        this("Europe/Warsaw", "pl", "&8[&c&lInferno&4&l-Bossy&8] ");
    }
}