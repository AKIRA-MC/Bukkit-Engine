package fr.rhodless.bukkit.command.parameter.defaults;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import fr.rhodless.bukkit.command.parameter.PType;
import fr.rhodless.bukkit.util.chat.CC;

import java.util.ArrayList;
import java.util.List;

public class IntegerType implements PType<Integer> {

    @Override
    public Integer transform(CommandSender sender, String source) {
        try {
            return (Integer.parseInt(source));
        } catch (NumberFormatException exception) {
            sender.sendMessage(CC.error("Ce nombre n'est pas valide."));
            return (null);
        }
    }

    @Override
    public List<String> complete(Player sender, String string) {
        return new ArrayList<>();
    }
}
