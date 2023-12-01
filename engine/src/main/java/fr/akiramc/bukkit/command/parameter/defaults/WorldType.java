package fr.akiramc.bukkit.command.parameter.defaults;

import fr.akiramc.bukkit.command.parameter.PType;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class WorldType implements PType<World> {
    @Override
    public World transform(CommandSender sender, String string) {
        World world = sender.getServer().getWorld(string);
        if (world == null) {
            sender.sendMessage("This world does not exist.");
            return null;
        }

        return world;
    }

    @Override
    public List<String> complete(Player sender, String string) {
        List<String> completions = new ArrayList<>();

        for (World world : sender.getServer().getWorlds()) {
            if (world.getName().toLowerCase().startsWith(string.toLowerCase())) {
                completions.add(world.getName());
            }
        }

        return (completions);
    }
}
