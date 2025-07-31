package fr.akiramc.bukkit.player.listener;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.player.BukkitPlayer;
import fr.akiramc.bukkit.player.EngineBukkitPlayer;
import fr.akiramc.bukkit.player.chat.ChatData;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.bukkit.BukkitServerData;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import fr.akiramc.shared.server.bukkit.impl.practice.PracticeServerData;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

@RequiredArgsConstructor
public class ChatListener implements Listener {
    private static final long[] SMALL_ROOM_CHAT_LIMITS = new long[]{1000L, 2L, 15000L, 6L, 60000L, 15L};

    private final BukkitEngine bukkitEngine;

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAsyncPlayerTalkedLowest(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        EngineBukkitPlayer bukkitPlayer = bukkitEngine.getPlayerHandler().getPlayer(player);
        ServerData serverData = API.getServerHandler().getServer(Bukkit.getIp(), Bukkit.getPort());

        ChatData chatData = bukkitEngine.getPlayerHandler().getPlayer(player).getChatData();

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
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "chat_cooldown", String.valueOf(time)));
            return;
        }

        if (serverData instanceof BukkitServerData) {
            Punishment punishment = bukkitPlayer.getPunishment(BukkitServerType.ALL, PunishmentType.MUTE);

            if (punishment != null) {
                player.sendMessage(bukkitEngine.getStaffHandler().getMuteComponent(player.getUniqueId(), punishment));
                event.setCancelled(true);
                return;
            }
        }

        if (serverData instanceof PracticeServerData) {
            return;
        }

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        Rank rank = profile.getDisplayRank();
        ChatColor chatColor = rank.getWeight() <= 0 ? ChatColor.GRAY : ChatColor.WHITE;
        Guild guild = profile.getGuild();

        event.setCancelled(true);
        TextComponent prefix = new TextComponent(profile.getDisplayPrefix() + (profile.getDisplayRank().isSpaceAfterPrefix() ? " " : ""));

        TextComponent name = new TextComponent(player.getName());
        String rankPrefix = profile.getDisplayPrefix();
        String nameColor = rank.isSpaceAfterPrefix() ? rankPrefix.substring(rankPrefix.length() - 1) : rankPrefix.substring(1, 2);
        name.setColor(ChatColor.getByChar(nameColor).asBungee());

        /*TextComponent guildTag = new TextComponent(guild == null ? "" : " §7[" + guild.getTag() + "]");
        if (guild != null) {
            /*guildTag.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TextComponent[]{new TextComponent(
                    "§e§l" + guild.getName() + "\n" +
                            " " + "\n" +
                            "§8┃ Informations:" + "\n" +
                            " §8» §7Membres: §a" + guild.getMembers().size() + "§8/§a" + guild.getSlots() + "\n" +
                            " §8» §7Création: §b" + TimeUtil.formatDate(guild.getCreationDate()) + "\n" +
                            " §8» §7Niveaux: §d" + guild.getLevel() + " §5✦" + "\n" +
                            " §8» §7Experience: §d" + guild.getExperience() + "/" + guild.getExperienceNeeded() + "\n" +
                            " " + "\n" +
                            "§6§l» §eGuilde: §c" + guild.getName()
            )})); // todo fix this
            //guildTag.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/guild info " + guild.getName()));
        }*/

        TextComponent arrow = new TextComponent(" §8§l» ");

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            TextComponent message = new TextComponent(event.getMessage());
            message.setColor(chatColor.asBungee());

            if (message.getText().startsWith(onlinePlayer.getName()) || message.getText().contains(onlinePlayer.getName() + " ")
                    || message.getText().endsWith(" " + onlinePlayer.getName())) {
                message.setText(message.getText().replace(onlinePlayer.getName(), "§b@" + onlinePlayer.getName() + chatColor));
                onlinePlayer.playSound(onlinePlayer.getLocation(), Sound.NOTE_PLING, 1.0F, 1.0F);
            }

            onlinePlayer.spigot().sendMessage(prefix, name, arrow, message);
        }
    }
}
