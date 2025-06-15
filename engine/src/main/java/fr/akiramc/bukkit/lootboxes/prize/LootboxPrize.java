package fr.akiramc.bukkit.lootboxes.prize;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.function.Consumer;

public interface LootboxPrize {

    PrizeRarity rarity();
    String name();
    ItemStack icon();

    Consumer<Player> provider();
}
