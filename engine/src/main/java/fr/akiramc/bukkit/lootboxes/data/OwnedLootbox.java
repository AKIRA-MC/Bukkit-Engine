package fr.akiramc.bukkit.lootboxes.data;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter @Getter @AllArgsConstructor
public class OwnedLootbox {

    private LootboxType type;
    private long date;

}
