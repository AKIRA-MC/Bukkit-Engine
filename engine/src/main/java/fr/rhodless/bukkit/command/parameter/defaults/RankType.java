package fr.rhodless.bukkit.command.parameter.defaults;

import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.command.parameter.PType;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.shared.rank.Rank;
import fr.rhodless.shared.rank.RankHandler;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class RankType implements PType<Rank> {
    @Override
    public Rank transform(CommandSender sender, String string) {
        RankHandler rankHandler = BukkitEngine.getInstance().getClientAPI().getRankHandler();

        Rank rank = rankHandler.getRank(string);
        if (rank == null) {
            sender.sendMessage(CC.error("Le grade §4" + string + " §cn'existe pas."));
            return null;
        }

        return rank;
    }

    @Override
    public List<String> complete(Player sender, String string) {
        List<String> toReturn = new ArrayList<>();

        RankHandler rankHandler = BukkitEngine.getInstance().getClientAPI().getRankHandler();
        for (Rank rank : rankHandler.getRanks()) {
            if (rank.getId().toLowerCase().startsWith(string.toLowerCase())) {
                toReturn.add(rank.getId());
            }
        }

        return toReturn;
    }
}
