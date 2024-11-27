package fr.akiramc.bukkit.command.parameter.defaults;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.rank.RankHandler;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class RankType implements PType<Rank> {
    private final BukkitEngine bukkitEngine;

    @Override
    public Rank transform(CommandSender sender, String string) {
        RankHandler rankHandler = bukkitEngine.getClientAPI().getRankHandler();

        Rank rank = rankHandler.getRank(string);
        if (rank == null) {
            if (sender instanceof Player player) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "invalid_rank", string));
            }
            return null;
        }

        return rank;
    }

    @Override
    public List<String> complete(Player sender, String string) {
        List<String> toReturn = new ArrayList<>();

        RankHandler rankHandler = bukkitEngine.getClientAPI().getRankHandler();
        for (Rank rank : rankHandler.getRanks()) {
            if (rank.getId().toLowerCase().startsWith(string.toLowerCase())) {
                toReturn.add(rank.getId());
            }
        }

        return toReturn;
    }
}
