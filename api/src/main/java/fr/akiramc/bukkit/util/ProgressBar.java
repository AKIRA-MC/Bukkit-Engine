package fr.akiramc.bukkit.util;

import com.google.common.base.Strings;
import org.bukkit.ChatColor;

/**
 * Utility class to create progress bars.
 */
public class ProgressBar {
    public static String getProgressBar(int current, int max, int totalBars) {
        return getProgressBar(current, max, totalBars, '|', ChatColor.GREEN, ChatColor.GOLD, ChatColor.GRAY);
    }

    public static String getProgressBar(int current, int max, int totalBars, char symbol, ChatColor completedColor,
                                        ChatColor middleColor, ChatColor notCompletedColor) {
        float percent = (float) current / max;
        int progressBars = (int) (totalBars * percent);

        try {
            return Strings.repeat(completedColor.toString() + symbol, progressBars)
                    + middleColor.toString() + symbol
                    + Strings.repeat(notCompletedColor.toString() + symbol, totalBars - progressBars);
        } catch (Exception ignored) {
        }

        return "";
    }

    public static String getSimpleProgressBar(int current, int max, int totalBars, char symbol,
                                              ChatColor completedColor, ChatColor notCompletedColor) {
        if (current > max) {
            current = max;
        }

        float percent = (float) current / max;
        int progressBars = (int) (totalBars * percent);

        return completedColor.toString() + Strings.repeat(String.valueOf(symbol), progressBars) +
                notCompletedColor.toString() + (Strings.repeat(String.valueOf(symbol), totalBars - progressBars));
    }
}
