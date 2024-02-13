package fr.akiramc.bukkit.listener;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.player.chat.ChatData;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.util.NumberUtils;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

@RequiredArgsConstructor
public class ChatListener implements Listener {
    private static final long[] SMALL_ROOM_CHAT_LIMITS = new long[]{1000L, 2L, 15000L, 6L, 60000L, 15L};
    private static final long[] COMMANDS_LIMITS = new long[]{500L, 2L, 1000L, 3L, 15000L, 30L, 30000L, 30L};

    private final BukkitEngine bukkitEngine;

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();

        String command = event.getMessage().split(" ", 2)[0].toLowerCase();

        if (command.indexOf(58) != -1) {
            event.setCancelled(true);
            return;
        }

        ChatData chatData = BukkitEngine.getInstance().getPlayerHandler().getPlayer(player).getChatData();

        long wait = chatData.getCommandsLimitZone().limited(COMMANDS_LIMITS);
        if (wait != 0L) {
            double time = Math.ceil((double) (wait / 100L)) / 10.0;
            if (time < 0.1) {
                time = 0.1;
            }

            event.setCancelled(true);
            player.sendMessage(CC.error("Veuillez patienter avant d'envoyer une commande (" + time + "s)."));
            return;
        }

        chatData.getCommandsLimitZone().add();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAsyncPlayerTalkedLowest(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();

        ChatData chatData = BukkitEngine.getInstance().getPlayerHandler().getPlayer(player).getChatData();

        if (event.isCancelled()) {
            return;
        }

        long wait;
        synchronized (chatData.getChatLimitZone()) {
            wait = chatData.getChatLimitZone().limited(SMALL_ROOM_CHAT_LIMITS);
            if (wait == 0L) {
                chatData.getChatLimitZone().add();
            }
        }

        if (wait != 0L) {
            double time = Math.ceil((double) (wait / 100L)) / 10.0;
            if (time < 0.1) {
                time = 0.1;
            }

            event.setCancelled(true);
            player.sendMessage(CC.error("Veuillez patienter avant d'envoyer votre prochain message (" + time + "s)."));
            return;
        }

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        Rank rank = profile.getRanks().getActiveGrant().getRank();
        ChatColor chatColor = rank.getWeight() > 0 ? ChatColor.WHITE : ChatColor.GRAY;
        Guild guild = profile.getGuild();

        event.setCancelled(true);
        TextComponent prefix = new TextComponent(rank.getPrefix() + (rank.isSpaceAfterPrefix() ? " " : ""));

        TextComponent name = new TextComponent(player.getName());
        String rankPrefix = rank.getPrefix();
        String nameColor = rank.isSpaceAfterPrefix() ? rankPrefix.substring(rankPrefix.length() - 1) : rankPrefix.substring(1, 2);
        name.setColor(ChatColor.getByChar(nameColor).asBungee());

        TextComponent guildTag = new TextComponent(guild == null ? "" : " §7[" + guild.getTag() + "]");
        if (guild != null) {
            guildTag.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{new TextComponent(
                    "§e§l" + guild.getName() + "\n" +
                            " " + "\n" +
                            "§8┃ §7Informations :" + "\n" +
                            " §8» §7Membres : §a" + guild.getMembers().size() + "§8/§a10" + "\n" +
                            " §8» §7Création : §b" + TimeUtil.formatDate(guild.getCreationDate()) + "\n" +
                            " §8» §7Experience : §d" + NumberUtils.coolFormat(guild.getExperience()) + " §5✦" + "\n" +
                            " " + "\n" +
                            "§f§l» §eGuilde : §c" + guild.getName()
            )}));
            guildTag.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/guild info " + guild.getName()));
        }

        TextComponent arrow = new TextComponent(" §8» ");

        TextComponent message = new TextComponent(event.getMessage());
        message.setColor(chatColor.asBungee());

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (message.getText().startsWith(onlinePlayer.getName()) || message.getText().contains(onlinePlayer.getName() + " ")
                    || message.getText().endsWith(" " + onlinePlayer.getName())) {
                message.setText(message.getText().replace(onlinePlayer.getName(), "§e@" + onlinePlayer.getName() + chatColor));
                onlinePlayer.playSound(onlinePlayer.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
            }

            onlinePlayer.spigot().sendMessage(prefix, name, guildTag, arrow, message);
        }
    }
}
