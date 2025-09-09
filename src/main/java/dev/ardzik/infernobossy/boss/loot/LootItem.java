package dev.ardzik.infernobossy.boss.loot;

import org.bukkit.Material;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@ConfigSerializable
public record LootItem(
        @Setting("item") Material item,
        @Setting("chance") double chance,
        @Setting("amount") String amount
) {}