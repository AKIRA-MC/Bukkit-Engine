package fr.akiramc.bukkit.server.lootbox.gain;

import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.lootbox.LootBoxRarity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface LootBoxGain {

    String getName();

    ItemStack getIcon();

    LootBoxRarity getRarity();

    /**
     * Gives the loot box to the player.
     *
     * @param player The player to give the gain.
     * @return true if the loot was successfully given (not duplicated).
     */
    boolean give(Profile profile);

    /**
     * Fallback method to be called if the gain cannot be given.
     *
     * @param player The player to fall back to.
     * @return The fallback loot box gain, or null if no fallback is available.
     */
    @Nullable
    default LootBoxGain fallBack(Player player) {
        return null;
    }

    default String getFallBackName() {
        return getName();
    }
}
