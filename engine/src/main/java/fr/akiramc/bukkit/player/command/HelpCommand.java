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

    @Command(names = {"aide", "help", "store", "boutique", "shop", "discord", "twitter"})
    public void helpCommand(Player sender) {
        // todo remake this
        sender.sendMessage(" ");
        sender.sendMessage(" §6§l┃§e §lAide§7 » §fCommandes du Serveur");
        sender.sendMessage(" ");
        sender.sendMessage(" §f▪ §6/§eignore §8- §fIgnorer un joueur");
        sender.sendMessage(" §f▪ §6/§efriend §8- §fCommandes d'amis");
        sender.sendMessage(" §f▪ §6/§eguild §8- §fCommandes de guilde");
        sender.sendMessage(" §f▪ §6/§eprofile §8- §fVisualiser votre profil");
        sender.sendMessage(" §f▪ §6/§esettings §8- §fGérer vos paramètres");
        sender.sendMessage(" §f▪ §6/§erejoin §8- §fRevenir sur votre partie");
        sender.sendMessage(" §f▪ §6/§emsg §8- §fEnvoyer un messsage privé");
        sender.sendMessage(" §f▪ §6/§ehub §8- §fRevenir au hub");
        sender.sendMessage(" ");

        TextComponent discordComponent = new TextComponent("[➽ Discord]");
        discordComponent.setColor(ChatColor.DARK_AQUA);
        discordComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{
                new TextComponent("§fClique-§aici§f pour rejoindre notre §3Discord §f!")
        }));
        discordComponent.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://discord.gg/akiramc"));

        TextComponent twitterComponent = new TextComponent(" [➽ Twitter]");
        twitterComponent.setColor(ChatColor.AQUA);
        twitterComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{
                new TextComponent("§fClique-§aici§f pour rejoindre notre §bTwitter §f!")
        }));
        twitterComponent.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://twitter.com/AkiraServ"));

        TextComponent shopComponent = new TextComponent(" [➽ Boutique]");
        shopComponent.setColor(ChatColor.YELLOW);
        shopComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{
                new TextComponent("§fClique pour rejoindre notre §eBoutique §f!")
        }));
        shopComponent.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://store.akiramc.fr/"));

        TextComponent prefixComponent = new TextComponent();
        TextComponent click = new TextComponent("§8 (§e« §7Clique§8)");

        prefixComponent.addExtra(discordComponent);
        prefixComponent.addExtra(twitterComponent);
        prefixComponent.addExtra(shopComponent);
        prefixComponent.addExtra(click);

        //sender.spigot().sendMessage(prefixComponent);
        sender.spigot().sendMessage(discordComponent, twitterComponent, shopComponent, click);

        sender.sendMessage(" ");
    }
}
