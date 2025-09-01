package fr.akiramc.bukkit.util.nms;

import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.module.title.TitleModule;
import com.lunarclient.apollo.module.title.TitleType;
import fr.akiramc.bukkit.BukkitAPI;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.minecraft.server.v1_8_R3.IChatBaseComponent;
import net.minecraft.server.v1_8_R3.PacketPlayOutChat;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.time.Duration;
import java.time.temporal.ChronoUnit;

@SuppressWarnings("all")
public class Title {

    public static void sendTitle(Player player, Integer fadeIn, Integer stay, Integer fadeOut, String message) {
        sendTitle(player, fadeIn, stay, fadeOut, message, null);
    }

    public static void sendActionBar(Player p, String msg) {
        CraftPlayer pl = (CraftPlayer) p;
        IChatBaseComponent cbc = IChatBaseComponent.ChatSerializer.a("{\"text\": \"" + msg + "\"}");
        PacketPlayOutChat ppoc = new PacketPlayOutChat(cbc, (byte) 2);
        (pl.getHandle()).playerConnection.sendPacket(ppoc);
    }

    public static void sendActionBar(String msg) {
        for (Player p : Bukkit.getOnlinePlayers()) {
            sendActionBar(p, msg);
        }
    }

    public static void sendSubtitle(Player player, Integer fadeIn, Integer stay, Integer fadeOut, String message) {
        sendTitle(player, fadeIn, stay, fadeOut, null, message);
    }

    public static void sendFullTitle(Player player, Integer fadeIn, Integer stay, Integer fadeOut, String title, String subtitle) {
        sendTitle(player, fadeIn, stay, fadeOut, title, subtitle);
    }

    public static void sendPacket(Player player, Object packet) {
        try {
            Object handle = player.getClass().getMethod("getHandle", new Class[0]).invoke(player);
            Object playerConnection = handle.getClass().getField("playerConnection").get(handle);
            playerConnection.getClass().getMethod("sendPacket", new Class[]{getNMSClass("Packet")}).invoke(playerConnection, packet);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Class<?> getNMSClass(String name) {
        String version = Bukkit.getServer().getClass().getPackage().getName().split("\\.")[3];
        try {
            return Class.forName("net.minecraft.server." + version + "." + name);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void sendTitle(Player player, Integer fadeIn, Integer stay, Integer fadeOut, String title, String subtitle) {
        BukkitAPI.getExecutorService().execute(() -> {
            if (player == null || BukkitAPI.isLegacyVersion(player)) {
                TitleModule titleModule = Apollo.getModuleManager().getModule(TitleModule.class);
                Apollo.getPlayerManager().getPlayer(player.getUniqueId()).ifPresent(apolloPlayer -> {
                    Duration fadeOutDuration = fadeOut == 0 ? Duration.ZERO : Duration.ofMillis(fadeOut * 10);
                    Duration fadeInDuration = fadeIn == 0 ? Duration.ZERO : Duration.ofMillis(fadeIn * 10);
                    com.lunarclient.apollo.module.title.Title.TitleBuilder titleBuilder = com.lunarclient.apollo.module.title.Title.builder()
                            .scale(1.0F).displayTime(Duration.ofMillis(stay * 10)).fadeInTime(fadeInDuration).fadeOutTime(fadeOutDuration)
                            .type(TitleType.TITLE).message(LegacyComponentSerializer.legacyAmpersand().deserialize(title));
                    com.lunarclient.apollo.module.title.Title.TitleBuilder subTitleBuilder = com.lunarclient.apollo.module.title.Title.builder()
                            .scale(1.0F).displayTime(Duration.ofMillis(stay * 10)).fadeInTime(fadeInDuration).fadeOutTime(fadeOutDuration)
                            .type(TitleType.SUBTITLE).message(LegacyComponentSerializer.legacyAmpersand().deserialize(subtitle));
                    titleModule.displayTitle(apolloPlayer, titleBuilder.build());
                    titleModule.displayTitle(apolloPlayer, subTitleBuilder.build());
                });
                return;
            }

            try {
                if (title != null) {
                    Object e = getNMSClass("PacketPlayOutTitle").getDeclaredClasses()[0].getField("TIMES").get(null);
                    Object chatTitle = getNMSClass("IChatBaseComponent").getDeclaredClasses()[0].getMethod("a",
                            new Class[]{String.class}).invoke(null, "{\"text\":\"" + title + "\"}");
                    Constructor<?> subtitleConstructor = getNMSClass("PacketPlayOutTitle").getConstructor(getNMSClass("PacketPlayOutTitle")
                            .getDeclaredClasses()[0], getNMSClass("IChatBaseComponent"), int.class, int.class, int.class);
                    Object titlePacket = subtitleConstructor.newInstance(new Object[]{e, chatTitle, fadeIn, stay, fadeOut});
                    sendPacket(player, titlePacket);
                    e = getNMSClass("PacketPlayOutTitle").getDeclaredClasses()[0].getField("TITLE").get(null);
                    chatTitle = getNMSClass("IChatBaseComponent").getDeclaredClasses()[0].getMethod("a", new Class[]{String.class})
                            .invoke(null, "{\"text\":\"" + title + "\"}");
                    subtitleConstructor = getNMSClass("PacketPlayOutTitle").getConstructor(getNMSClass("PacketPlayOutTitle").getDeclaredClasses()[0],
                            getNMSClass("IChatBaseComponent"));
                    titlePacket = subtitleConstructor.newInstance(new Object[]{e, chatTitle});
                    sendPacket(player, titlePacket);
                }
                if (subtitle != null) {
                    Object e = getNMSClass("PacketPlayOutTitle").getDeclaredClasses()[0].getField("TIMES").get(null);
                    Object chatSubtitle = getNMSClass("IChatBaseComponent").getDeclaredClasses()[0].getMethod("a", new Class[]{String.class})
                            .invoke(null, "{\"text\":\"" + title + "\"}");
                    Constructor<?> subtitleConstructor = getNMSClass("PacketPlayOutTitle").getConstructor(getNMSClass("PacketPlayOutTitle")
                            .getDeclaredClasses()[0], getNMSClass("IChatBaseComponent"), int.class, int.class, int.class);
                    Object subtitlePacket = subtitleConstructor.newInstance(new Object[]{e, chatSubtitle, fadeIn, stay, fadeOut});
                    sendPacket(player, subtitlePacket);
                    e = getNMSClass("PacketPlayOutTitle").getDeclaredClasses()[0].getField("SUBTITLE").get(null);
                    chatSubtitle = getNMSClass("IChatBaseComponent").getDeclaredClasses()[0].getMethod("a", new Class[]{String.class})
                            .invoke(null, "{\"text\":\"" + subtitle + "\"}");
                    subtitleConstructor = getNMSClass("PacketPlayOutTitle").getConstructor(new Class[]{getNMSClass("PacketPlayOutTitle")
                            .getDeclaredClasses()[0], getNMSClass("IChatBaseComponent"), int.class, int.class, int.class});
                    subtitlePacket = subtitleConstructor.newInstance(e, chatSubtitle, fadeIn, stay, fadeOut);
                    sendPacket(player, subtitlePacket);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public static void clearTitle(Player player) {
        if (player == null || BukkitAPI.isLegacyVersion(player)) {
            TitleModule titleModule = Apollo.getModuleManager().getModule(TitleModule.class);
            Apollo.getPlayerManager().getPlayer(player.getUniqueId()).ifPresent(titleModule::resetTitles);
            return;
        }

        sendTitle(player, 0, 0, 0, "", "");
    }

    public static void sendTabTitle(Player player, String header, String footer) {
        if (header == null)
            header = "";
        if (footer == null)
            footer = "";
        try {
            Object tabHeader = getNMSClass("IChatBaseComponent").getDeclaredClasses()[0].getMethod("a",
                    new Class[]{String.class}).invoke(null, new Object[]{"{\"text\":\"" + header + "\"}"});
            Object tabFooter = getNMSClass("IChatBaseComponent").getDeclaredClasses()[0].getMethod("a",
                    new Class[]{String.class}).invoke(null, new Object[]{"{\"text\":\"" + footer + "\"}"});
            Constructor<?> titleConstructor = getNMSClass("PacketPlayOutPlayerListHeaderFooter").getConstructor(new Class[0]);
            Object packet = titleConstructor.newInstance();
            Field aField = packet.getClass().getDeclaredField("a");
            aField.setAccessible(true);
            aField.set(packet, tabHeader);
            Field bField = packet.getClass().getDeclaredField("b");
            bField.setAccessible(true);
            bField.set(packet, tabFooter);
            sendPacket(player, packet);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}