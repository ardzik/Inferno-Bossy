package dev.ardzik.infernobossy.boss.loot;

import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Setting;
import java.util.Collections;
import java.util.List;

@ConfigSerializable
public record LootTable(
        @Setting("exp") int exp,
        @Setting("money") double money,
        @Setting("items") List<LootItem> items,
        @Setting("commands") List<String> commands
) {
    // Ten specjalny konstruktor (compact constructor) jest wywoływany ZAWSZE.
    // Upewniamy się tutaj, że jeśli listy 'items' lub 'commands' nie istnieją w pliku .yml,
    // to zamiast `null` dostaniemy puste, bezpieczne listy.
    public LootTable {
        if (items == null) {
            items = Collections.emptyList();
        }
        if (commands == null) {
            commands = Collections.emptyList();
        }
    }
}