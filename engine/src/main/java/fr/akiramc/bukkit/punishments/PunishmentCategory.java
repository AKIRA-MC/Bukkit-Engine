package fr.akiramc.bukkit.punishments;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;

@Getter
@RequiredArgsConstructor
public enum PunishmentCategory {
    CHEAT("Cheat", new ItemStack(Material.DIAMOND_SWORD)),
    GAMEPLAY("Gameplay", new ItemStack(Material.BOAT)),
    OTHER("Autre", new ItemStack(Material.BARRIER)),
    TEXT_CHAT("Chat", new ItemStack(Material.ENCHANTED_BOOK)),
    VOICE_CHAT("Vocal", new ItemStack(Material.BOOKSHELF)),

    ;

    private final String name;
    private final ItemStack displayItem;
}
