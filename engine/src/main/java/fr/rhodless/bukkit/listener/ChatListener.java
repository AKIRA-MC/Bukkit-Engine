package fr.rhodless.bukkit.listener;

import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.player.chat.ChatData;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.shared.API;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.shared.rank.Rank;
import io.stryx.spigot.api.event.world.ChunkPreLoadEvent;
import lombok.RequiredArgsConstructor;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

import java.util.regex.Pattern;

@RequiredArgsConstructor
public class ChatListener implements Listener {
    private static final long[] SMALL_ROOM_CHAT_LIMITS = new long[]{1000L, 2L, 15000L, 6L, 60000L, 15L};
    private static final long[] COMMANDS_LIMITS = new long[]{500L, 2L, 1000L, 3L, 15000L, 30L, 30000L, 30L};

    private final BukkitEngine bukkitEngine;

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        Player player = event.getPlayer();

        String command = event.getMessage().split(" ", 2)[0].toLowerCase();

        if (command.contains(":")) {
            event.setCancelled(true);
            player.sendMessage(CC.error("Cette commande n'existe pas. Utilisez la commande /aide pour voir la liste des commandes disponibles."));
            return;
        }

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

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    public void onAsyncPlayerTalkedLowest(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();

        ChatData chatData = BukkitEngine.getInstance().getPlayerHandler().getPlayer(player).getChatData();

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
            player.sendMessage(ChatColor.DARK_RED + "┃ " + ChatColor.RED + "Veuillez patienter avant d'envoyer votre prochain message (" + time + "s).");
            return;
        }

        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        Rank rank = profile.getRanks().getActiveGrant().getRank();
        ChatColor chatColor = rank.getWeight() > 0 ? ChatColor.WHITE : ChatColor.GRAY;

        event.setFormat(rank.getPrefix() + (rank.isSpaceAfterPrefix() ? " " : "") + "%1$s §8» " + chatColor + "%2$s");
    }

    private static boolean isBlank(CharSequence str) {
        int strLen;
        if (str != null && (strLen = str.length()) != 0) {
            for (int i = 0; i < strLen; ++i) {
                if (!Character.isWhitespace(str.charAt(i))) {
                    return false;
                }
            }
            return true;
        }
        return true;
    }

    private static Pattern serverPattern(String str) {
        StringBuilder sb = new StringBuilder();
        sb.append("(?i).*");
        for (int i = 0; i < str.length(); ++i) {
            if (i != 0) {
                sb.append("[^a-zA-Z]*");
            }
            sb.append(Pattern.quote(String.valueOf(str.charAt(i))));
        }
        sb.append(".*");
        return Pattern.compile(sb.toString());
    }

    private static Pattern ipPattern(String str) {
        return Pattern.compile("(?i).*" + Pattern.quote(str) + ".*");
    }
}
