package fr.akiramc.bukkit.util;

import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;

import java.util.ArrayList;
import java.util.List;

public class BukkitTimeUtil {
    public static String compactedDuration(long duration) {
        // Cas spéciaux
        if (duration == -2L) {
            return "Indéterminé";
        }
        if (duration == -1L) {
            return "Permanent";
        }
        if (duration <= 0L) {
            return "0s";
        }

        // Conversion en unités de temps
        long totalSeconds = duration / 1000L;
        long totalMinutes = totalSeconds / 60L;

        long hours = totalMinutes / 60L;
        long minutes = totalMinutes % 60L;
        long seconds = totalSeconds % 60L;

        List<String> parts = new ArrayList<>();

        // Logique d'affichage : maximum 2 unités, en partant de la plus grande
        if (hours > 0) {
            parts.add(hours + "h");
            if (minutes > 0) {
                parts.add(minutes + "m");
            }
        } else if (minutes > 0) {
            parts.add(minutes + "m");
            if (seconds > 0) {
                parts.add(seconds + "s");
            }
        } else {
            parts.add(seconds + "s");
        }

        return String.join(" ", parts);
    }
}
