package fr.akiramc.bukkit.server.lootbox.gain.profile;

import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.profile.modules.coins.ProfileCoins;
import fr.akiramc.shared.profile.modules.lootbox.LootBoxRarity;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class CoinLootBoxGain implements ProfileLootBoxGain {

    private final int amount;

    public CoinLootBoxGain(int amount) {
        this.amount = amount;
    }

    @Override
    public LootBoxRarity getRarity() {
        return LootBoxRarity.RARE;
    }

    @Override
    public boolean give(Player player, Profile profile, ProfileHandler profileHandler) {
        ProfileCoins coins = profile.getCoins();
        coins.addCoins(this.amount, false);

        return true;
    }

    @Override
    public String getName() {
        return "§e" + amount + " Coin(s) ⛁";
    }

    @Override
    public ItemStack getIcon() {
        return new ItemBuilder(Material.SKULL_ITEM, 1, (byte) 3).setTextureUrl("95fd67d56ffc53fb360a17879d9b5338d7332d8f129491a5e17e8d6e8aea6c3a").toItemStack();
    }

}
