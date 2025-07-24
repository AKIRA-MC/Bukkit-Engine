package fr.akiramc.bukkit.server.lootbox.gain.profile;

import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.profile.modules.coins.ProfileCoins;
import fr.akiramc.shared.profile.modules.lootbox.LootBoxRarity;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class HostLootBoxGain implements ProfileLootBoxGain {

    private final int amount;

    public HostLootBoxGain(int amount) {
        this.amount = amount;
    }

    @Override
    public LootBoxRarity getRarity() {
        return LootBoxRarity.LEGENDARY;
    }

    @Override
    public boolean give(Player player, Profile profile, ProfileHandler profileHandler) {

        //profile.setHosts(profile.getHosts() + amount);

        //profileHandler.saveProfile(profile);

        return true;
    }

    @Override
    public String getName() {
        return "§6" + amount + " Host(s)";
    }

    @Override
    public ItemStack getIcon() {
        return new ItemBuilder(Material.SKULL_ITEM, 1, (byte) 3).setTextureUrl("883dd0f90df05fe6a09aaccaf54bc043e455e1c865bda1fd272e3f47fb9bb910").toItemStack();
    }

}
