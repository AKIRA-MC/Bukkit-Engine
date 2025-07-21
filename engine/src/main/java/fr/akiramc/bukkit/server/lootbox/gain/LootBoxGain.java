package fr.akiramc.bukkit.server.lootbox.gain;

import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public interface LootBoxGain {

    String getName();

    ItemStack getIcon();

    /**
     * Gives the loot box to the player.
     *
     * @param player The player to give the gain.
     * @return true if the loot was successfully given (not duplicated).
     */
    boolean give(Player player);

    interface ProfileLootBoxGain extends LootBoxGain {

        @Override
        default boolean give(Player player) {
            ProfileHandler profileHandler = fr.akiramc.shared.API.getProfileHandler();
            Profile profile = profileHandler.getProfile(player.getUniqueId());
            return give(player, profile, profileHandler);
        }

        boolean give(Player player, Profile profile, ProfileHandler profileHandler);

    }

}
