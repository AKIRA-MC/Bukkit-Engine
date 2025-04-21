package fr.akiramc.bukkit.command.parameter.defaults;

import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.server.bukkit.BukkitServerType;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class BukkitServerTypeType implements PType<BukkitServerType> {
    @Override
    public BukkitServerType transform(CommandSender sender, String string) {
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

        String lowerInput = string.toLowerCase();

        for (BukkitServerType type : BukkitServerType.values()) {
            if (type == BukkitServerType.ALL) {
                continue;
            }

            String typeName = type.getName().toLowerCase();

            if (typeName.startsWith(lowerInput)) {
                completions.add(typeName);
            }
        }

        return completions;
    }
}