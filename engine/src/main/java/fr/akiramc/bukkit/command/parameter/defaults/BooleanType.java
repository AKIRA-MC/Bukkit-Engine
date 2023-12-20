package fr.akiramc.bukkit.command.parameter.defaults;

import fr.akiramc.bukkit.command.parameter.PType;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class BooleanType implements PType<Boolean> {
    private final List<String> possible = List.of("true", "false");

    @Override
    public Boolean transform(CommandSender sender, String string) {
        if (string.equalsIgnoreCase("true")) {
            return true;
        } else if (string.equalsIgnoreCase("false")) {
            return false;
        }
        return null;
    }

    @Override
    public List<String> complete(Player sender, String string) {
        List<String> completions = new ArrayList<>();
        for (String value : possible) {
            if (value.toLowerCase().startsWith(string.toLowerCase())) {
                completions.add(value);
            }
        }
        return completions;
    }
}
