package fr.akiramc.bukkit.server.lootbox.gain.profile;

import fr.akiramc.bukkit.server.lootbox.gain.LootBoxGain;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.ProfileHandler;
import org.bukkit.entity.Player;

public interface ProfileLootBoxGain extends LootBoxGain {

    @Override
    default boolean give(Player player) {
        ProfileHandler profileHandler = fr.akiramc.shared.API.getProfileHandler();
        Profile profile = profileHandler.getProfile(player.getUniqueId());
        return give(player, profile, profileHandler);
    }

    boolean give(Player player, Profile profile, ProfileHandler profileHandler);

}