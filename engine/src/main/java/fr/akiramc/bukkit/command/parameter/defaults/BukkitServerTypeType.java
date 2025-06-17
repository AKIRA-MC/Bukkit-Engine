package fr.akiramc.bukkit.command.parameter.defaults;

import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class BukkitServerTypeType implements PType<BukkitServerType> {
    public static final List<String> POSSIBLE_VALUES = List.of("practice", "uhc");

    @Override
    public BukkitServerType transform(CommandSender sender, String string) {
        if (!POSSIBLE_VALUES.contains(string.toLowerCase())) {
            sender.sendMessage(CC.prefix("§cCe type de serveur n'existe pas", CC.AKIRA_PREFIX));
            return null;
        }

        BukkitServerType bukkitServerType = BukkitServerType.fromName(string);
        if(bukkitServerType == null || bukkitServerType == BukkitServerType.ALL) {
            sender.sendMessage(CC.prefix("§cCe type de serveur n'existe pas", CC.AKIRA_PREFIX));
            return null;
        }

        return bukkitServerType;
    }

    @Override
    public List<String> complete(Player sender, String string) {
        List<String> completions = new ArrayList<>();
        for (String value : POSSIBLE_VALUES) {
            if (value.toLowerCase().startsWith(string.toLowerCase())) {
                completions.add(value);
            }
        }
        return completions;
    }
}