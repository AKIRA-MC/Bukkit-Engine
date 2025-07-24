package fr.akiramc.bukkit.server.lootbox.gain.profile;

import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.profile.modules.level.ProfileLevel;
import fr.akiramc.shared.profile.modules.lootbox.LootBoxRarity;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class XpLootBoxGain implements ProfileLootBoxGain {

    private final int amount;

    public XpLootBoxGain(int amount) {
        this.amount = amount;
    }

    @Override
    public LootBoxRarity getRarity() {
        return LootBoxRarity.COMMON;
    }

    @Override
    public boolean give(Player player, Profile profile, ProfileHandler profileHandler) {

        //ProfileLevel level = profile.getLevel();
        //level.addExperience(amount);

        //profileHandler.saveProfile(profile);

        return true;
    }

    @Override
    public String getName() {
        return "§a" + amount + " Expérience(s)";
    }

    @Override
    public ItemStack getIcon() {
        return new ItemBuilder(Material.SKULL_ITEM, 1, (byte) 3).setTextureUrl("348a7ea198ec4efd8b56bcda8aa4230039e04d1338ee98fa85897bd4f342d632").toItemStack();
    }

}
