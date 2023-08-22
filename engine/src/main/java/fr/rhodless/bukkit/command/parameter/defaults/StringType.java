package fr.rhodless.bukkit.command.parameter.defaults;


import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import fr.rhodless.bukkit.command.parameter.PType;

import java.util.ArrayList;
import java.util.List;

public class StringType implements PType<String> {

    public String transform(CommandSender sender, String source) {
        return source;
    }

    public List<String> complete(Player sender, String source) {
        return (new ArrayList<>());
    }

}