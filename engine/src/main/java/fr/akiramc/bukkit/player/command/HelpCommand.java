package fr.akiramc.bukkit.player.command;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.util.chat.CC;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class HelpCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = {"help", "aide", "discord"})
    public void helpCommand(Player sender) {
        sender.sendMessage(CC.translate(sender, "help_message"));
    }
}
