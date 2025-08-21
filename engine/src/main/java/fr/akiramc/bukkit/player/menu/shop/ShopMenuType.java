package fr.akiramc.bukkit.player.menu.shop;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;

@Getter
@RequiredArgsConstructor
public enum ShopMenuType {
    COINS("§e§lCoins", Material.GOLD_INGOT),
    UHC("§6§lUHC", Material.GOLDEN_APPLE),
    PRACTICE("§c§lPractice", Material.DIAMOND_SWORD);

    private final String name;
    private final Material material;
}
