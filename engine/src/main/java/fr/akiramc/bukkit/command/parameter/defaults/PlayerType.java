package fr.akiramc.bukkit.command.parameter.defaults;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.profile.Profile;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class PlayerType implements PType<Player> {
    private final BukkitEngine bukkitEngine;

    @Override
    public Player transform(CommandSender sender, String source) {
        if (sender instanceof Player && (source.equalsIgnoreCase("self") || source.isEmpty())) {
            return ((Player) sender);
        }
        if (!(sender instanceof Player) && (source.equalsIgnoreCase("self") || source.isEmpty())) {
            return (null);
        }

        Player player = Bukkit.getPlayer(source);

        if (player == null) {
            if (sender instanceof Player senderPlayer) {
                senderPlayer.sendMessage(CC.translate(CC.AKIRA_PREFIX, senderPlayer, "invalid_player", source));
            }
            return null;
        }

        return player;
    }

    @Override
    public List<String> complete(Player sender, String source) {
        List<String> completions = new ArrayList<>();

        for (Player player : Bukkit.getOnlinePlayers()) {
            Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
            if (player.getName().toLowerCase().startsWith(source.toLowerCase())) {
                if (!profile.getStaff().isStaff() || player.getName().equalsIgnoreCase(sender.getName())) {
                    completions.add(player.getName());
                }
            }
        }

        return (completions);
    }
}