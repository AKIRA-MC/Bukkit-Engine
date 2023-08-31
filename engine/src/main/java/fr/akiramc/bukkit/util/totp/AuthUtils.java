package fr.akiramc.bukkit.util.totp;

import com.google.common.escape.Escaper;
import com.google.common.net.UrlEscapers;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.net.URLEncoder;
import java.util.Arrays;

public class AuthUtils {

    public static String getQrImageURL(Player player, String key, String name) {
        Escaper urlEscaper = UrlEscapers.urlFragmentEscaper();
        return "https://chart.googleapis.com/chart?chs=128x128&cht=qr&chl=200x200&chld=M|0&cht=qr&chl=" + URLEncoder.encode("otpauth://totp/" + urlEscaper.escape(player.getName()) + "?secret=" + key + "&issuer=" + urlEscaper.escape(name));
    }

    public static int getHotbarSlotOfItem(ItemStack item, Player player) {
        if (item == null) return -1;
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getItem(i) != null && player.getInventory().getItem(i).equals(item)) {
                return i;
            }
        }
        return 0;
    }

    public static int getQrCodeSlot(Player player) {
        for (int i = 0; i < 9; i++) {
            ItemStack item = player.getInventory().getItem(i);

            if (item != null && item.hasItemMeta() && item.getItemMeta().hasLore() && item.getItemMeta().getLore().get(0).contains("QR")) {
                return i;
            }
        }
        return 0;
    }

    public static void removeQrMapFromInventory(Player player) {
        for (int i = 0; i < 9; i++) {
            ItemStack item = player.getInventory().getItem(i);

            if (item != null && item.hasItemMeta() && item.getItemMeta().hasLore() && item.getItemMeta().getLore().get(0).contains("QR")) {
                player.getInventory().remove(item);
            }
        }
    }

    public static String buildMessage(String[] args, int start) {
        if (start >= args.length) {
            return "";
        }
        return ChatColor.stripColor(String.join(" ", Arrays.copyOfRange(args, start, args.length)));
    }

    public static boolean checkCode(String key, int code) {
        GoogleAuthenticator googleAuthenticator = new GoogleAuthenticator();
        return googleAuthenticator.authorize(key, code);
    }
}
