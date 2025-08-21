package fr.akiramc.bukkit.player.command;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.player.menu.shop.ShopMenu;
import fr.akiramc.bukkit.player.menu.shop.ShopMenuType;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.bukkit.impl.practice.PracticeServerData;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class ShopCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = {"shop", "boutique", "store", "buy", "acheter"})
    public void shopCommand(Player player) {
        ServerData currentServerData = bukkitEngine.getClientAPI().getServerHandler().getCurrentFirstServerData();
        ShopMenuType type = currentServerData instanceof PracticeServerData ? ShopMenuType.PRACTICE : ShopMenuType.UHC;

        BukkitAPI.getMenuHandler().openMenu(player, new ShopMenu(bukkitEngine, type, null));
    }
}
