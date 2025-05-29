package fr.akiramc.bukkit.lootboxes.data;

import fr.akiramc.bukkit.lootboxes.entity.LootboxSkulls;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter @AllArgsConstructor
public enum LootboxType {

    GOLD(new ItemBuilder(Material.SKULL_ITEM, 1, (byte) 3)
            .setTexture(LootboxSkulls.GOLDEN_LOOTBOX_ICON.headValue())
            .setName("§eLootbox dorée").toItemStack()),
    FABULOUS(new ItemBuilder(Material.SKULL_ITEM, 1, (byte) 3)
            .setTexture(LootboxSkulls.FABULOUS_LOOTBOX_ICON.headValue())
            .setName("§dLootbox fabuleuse").toItemStack())

    ;

    private final ItemStack icon;

}
