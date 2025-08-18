package fr.akiramc.bukkit.server.cosmetic.card;

import fr.akiramc.bukkit.server.cosmetic.CosmeticItem;
import fr.akiramc.bukkit.server.lootbox.gain.LootBoxGain;
import fr.akiramc.bukkit.server.lootbox.gain.profile.CoinLootBoxGain;
import fr.akiramc.bukkit.server.lootbox.gain.profile.ProfileLootBoxGain;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.profile.modules.lootbox.LootBoxRarity;
import lombok.AllArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

@AllArgsConstructor
public class CardGain implements ProfileLootBoxGain {
    @Override
    public boolean give(Player player, Profile profile, ProfileHandler profileHandler) {
        return true;
    }

    @Override
    public @Nullable LootBoxGain fallBack(Player player) {
        return new CoinLootBoxGain(1000);
    }

    @Override
    public String getName() {
        return "§a§lCarte Gojo §8(§6Légendaire§8)";
    }

    @Override
    public ItemStack getIcon() {
        return Heads.GOJO.createItemStack(null);
    }

    @Override
    public LootBoxRarity getRarity() {
        return LootBoxRarity.LEGENDARY;
    }
}
