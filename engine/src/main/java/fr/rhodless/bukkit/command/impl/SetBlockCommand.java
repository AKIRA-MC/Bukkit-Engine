package fr.rhodless.bukkit.command.impl;

import fr.rhodless.bukkit.BukkitEngine;
import fr.rhodless.bukkit.command.annotations.Command;
import fr.rhodless.bukkit.command.annotations.Param;
import fr.rhodless.bukkit.util.chat.CC;
import fr.rhodless.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
public class SetBlockCommand {
    private final BukkitEngine bukkitEngine;

    @Command(names = "setblock", weight = RankWeight.MOD)
    public void setBlock(Player sender, @Param(name = "material") Material material) {
        if (!material.isBlock()) {
            sender.sendMessage(CC.error("§cL'item §4" + material.name() + "§c n'est pas un bloc."));
            return;
        }

        sender.getWorld().getBlockAt(sender.getLocation()).setType(material);
        sender.sendMessage(CC.prefix("§fVous avez placé un §abloc§f."));
    }
}
