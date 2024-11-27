package fr.akiramc.bukkit.command.parameter.defaults;

import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.util.chat.CC;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class DoubleType implements PType<Double> {

    @Override
    public Double transform(CommandSender sender, String source) {
        if (source.toLowerCase().contains("e")) {
            if (sender instanceof Player player) {
                sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "invalid_number"));
            }
            return null;
        }

        try {
            double parsed = Double.parseDouble(source);

            if (Double.isNaN(parsed) || !Double.isFinite(parsed)) {
                if (sender instanceof Player player) {
                    sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "invalid_number"));
                }
                return (null);
            }

            return (parsed);
        } catch (NumberFormatException exception) {
            if (sender instanceof Player player) {
                sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "invalid_number"));
            }
            return (null);
        }
    }

    @Override
    public List<String> complete(Player sender, String source) {
        return (new ArrayList<>());
    }
}