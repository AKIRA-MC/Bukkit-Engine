package fr.akiramc.bukkit.server.lootbox.collection;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class CollectionCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = "collection")
    public void collection(Player sender) {
        Profile profile = API.getProfileHandler().getProfile(sender.getUniqueId());

        BukkitAPI.getMenuHandler().openMenu(sender, new CollectionMenu(bukkitEngine));
    }
}
