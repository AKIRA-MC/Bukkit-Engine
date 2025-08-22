package fr.akiramc.bukkit.server.lootbox.gain.profile;

import fr.akiramc.bukkit.server.lootbox.gain.LootBoxGain;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import fr.akiramc.shared.profile.modules.lootbox.LootBoxRarity;
import fr.akiramc.shared.rank.role.LootBoxRole;
import lombok.AllArgsConstructor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

@AllArgsConstructor
public class CardLootBoxGain implements ProfileLootBoxGain {
    private final LootBoxRole role;

    @Override
    public boolean give(Player player, Profile profile, ProfileHandler profileHandler) {
        if (profile.getUnlockedRoles().contains(role.getName())) {
            return false;
        }

        profile.addUnlockedRole(role.getName());
        return true;
    }

    @Override
    public @Nullable LootBoxGain fallBack(Player player) {
        return new CoinLootBoxGain(role.getRarity() == LootBoxRarity.LEGENDARY ? 1500 : role.getRarity() == LootBoxRarity.RARE ? 750 : 375);
    }

    @Override
    public String getName() {

        String rarity = role.getRarity().getColor() + role.getRarity().getName();
        return role.getColor() + "§lCarte " + role.getName() + " §8(" + rarity + "§8)";
    }

    @Override
    public String getFallBackName() {
        return "§c§m" + role.getName() + "§r §7(§cDéjà débloqué§7)";
    }

    @Override
    public ItemStack getIcon() {
        return Heads.MUZAN.createItemStack(null);
    }

    @Override
    public LootBoxRarity getRarity() {
        return LootBoxRarity.LEGENDARY;
    }
}
