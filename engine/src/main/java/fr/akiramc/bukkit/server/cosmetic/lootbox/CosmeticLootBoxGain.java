package fr.akiramc.bukkit.server.cosmetic.lootbox;

import fr.akiramc.bukkit.server.cosmetic.CosmeticItem;
import fr.akiramc.bukkit.server.lootbox.gain.LootBoxGain;
import fr.akiramc.bukkit.server.lootbox.gain.profile.CoinLootBoxGain;
import fr.akiramc.bukkit.server.lootbox.gain.profile.ProfileLootBoxGain;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.profile.modules.cosmetic.ProfileCosmetics;
import fr.akiramc.shared.profile.modules.lootbox.LootBoxRarity;
import lombok.AllArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

@AllArgsConstructor
public class CosmeticLootBoxGain implements ProfileLootBoxGain {

    private final CosmeticItem item;

    @Override
    public boolean give(Player player, Profile profile, ProfileHandler profileHandler) {

        ProfileCosmetics cosmetics = profile.getCosmetics();
        boolean contains = cosmetics.hasCosmetic(item.getId());

        if(!contains) {
            cosmetics.addCosmetic(item.getId());
            profileHandler.saveProfile(profile);
        }

        return !contains;
    }

    @Override
    public @Nullable LootBoxGain fallBack(Player player) {
        return new CoinLootBoxGain(10);
    }

    @Override
    public String getName() {
        return item.getName();
    }

    @Override
    public ItemStack getIcon() {
        return item.getIcon().toItemStack();
    }

    @Override
    public LootBoxRarity getRarity() {
        return LootBoxRarity.RARE;
    }

}
