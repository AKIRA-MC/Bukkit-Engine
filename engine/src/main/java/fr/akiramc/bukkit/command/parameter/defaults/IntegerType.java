package fr.akiramc.bukkit.command.parameter.defaults;

import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.util.chat.CC;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class IntegerType implements PType<Integer> {

    @Override
    public Integer transform(CommandSender sender, String source) {
        try {
            return (Integer.parseInt(source));
        } catch (NumberFormatException exception) {
            if (sender instanceof Player player) {
                sender.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "invalid_number"));
            }
            return (null);
        }
    }

    @Override
    public List<String> complete(Player sender, String string) {
        return new ArrayList<>();
    }
}
