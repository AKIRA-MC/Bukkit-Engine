package fr.akiramc.bukkit.lootboxes.prize;

import org.bukkit.inventory.ItemStack;

public interface LootboxPrize {

    PrizeRarity rarity();
    String name();
    ItemStack icon();
}
