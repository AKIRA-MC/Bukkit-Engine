package fr.akiramc.bukkit.command.impl;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.rank.RankWeight;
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
