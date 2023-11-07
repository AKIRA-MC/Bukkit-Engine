package fr.akiramc.bukkit.command.impl;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.parameter.defaults.MaterialType;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

@RequiredArgsConstructor
public class UtilsCommands {
    private final BukkitEngine bukkitEngine;

    @Command(names = "setblock", weight = RankWeight.MOD_TEST)
    public void setBlock(Player sender, @Param(name = "material") Material material) {
        if (!material.isBlock()) {
            sender.sendMessage(CC.error("§cL'item §4" + MaterialType.getItemInternalName(material) + "§c n'est pas un bloc."));
            return;
        }

        sender.getWorld().getBlockAt(sender.getLocation()).setType(material);
        sender.sendMessage(CC.prefix("§fVous avez placé le bloc §e" + MaterialType.getItemInternalName(material) + " §fà votre position."));
    }

    @Command(names = "give", weight = RankWeight.MOD_TEST)
    public void giveItem(Player sender, @Param(name = "player") Player target, @Param(name = "material") Material material,
                         @Param(name = "amount", baseValue = "1") int amount, @Param(name = "data", baseValue = "0") int data) {
        ItemStack item = new ItemStack(material, amount, (short) data);

        TextComponent textComponent = new TextComponent(CC.prefix("§fVous avez donné l'item §e" + MaterialType.getItemInternalName(material) + " §fau joueur §a" +
                target.getName() + "§f."));
        HoverEvent hoverEvent = new HoverEvent(HoverEvent.Action.SHOW_ITEM, new BaseComponent[]{
                new TextComponent(CraftItemStack.asNMSCopy(item).save(new NBTTagCompound()).toString())
        });
        textComponent.setHoverEvent(hoverEvent);

        target.getInventory().addItem(new ItemStack(material, amount, (short) data));

        sender.spigot().sendMessage(textComponent);
    }
}
