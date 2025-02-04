package fr.akiramc.bukkit.server.command;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerChangeGameState;
import com.google.common.base.Strings;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.Command;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.parameter.defaults.EnchantType;
import fr.akiramc.bukkit.command.parameter.defaults.MaterialType;
import fr.akiramc.bukkit.util.Cuboid;
import fr.akiramc.bukkit.util.EffectUtils;
import fr.akiramc.bukkit.util.block.BlockLocation;
import fr.akiramc.bukkit.util.block.BlockUtils;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.bukkit.util.schematics.Schematic;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import org.bukkit.*;
import org.bukkit.block.Biome;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.io.File;
import java.text.DecimalFormat;

@RequiredArgsConstructor
public class UtilitiesCommand {
    public static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("##.0");

    private final BukkitEngine bukkitEngine;

    public static String getProgressBar(int current, int max, int totalBars) {
        return getProgressBar(current, max, totalBars, '|', ChatColor.GREEN, ChatColor.GOLD, ChatColor.GRAY);
    }

    public static String getProgressBar(int current, int max, int totalBars, char symbol, ChatColor completedColor,
                                        ChatColor middleColor, ChatColor notCompletedColor) {
        float percent = (float) current / max;
        int progressBars = (int) (totalBars * percent);

        try {
            return Strings.repeat(completedColor.toString() + symbol, progressBars)
                    + middleColor.toString() + symbol
                    + Strings.repeat(notCompletedColor.toString() + symbol, totalBars - progressBars);
        } catch (Exception ignored) {
        }

        return "";
    }

    @Command(names = "demo", weight = RankWeight.RESP)
    public void demo(Player player, @Param(name = "target") Player target) {
        WrapperPlayServerChangeGameState wrapper = new WrapperPlayServerChangeGameState(WrapperPlayServerChangeGameState.Reason.DEMO_EVENT, 0f);
        PacketEvents.getAPI().getPlayerManager().sendPacket(target, wrapper);
    }

    @Command(names = "credits", weight = RankWeight.RESP)
    public void credits(Player player, @Param(name = "target") Player target) {
        WrapperPlayServerChangeGameState wrapper = new WrapperPlayServerChangeGameState(WrapperPlayServerChangeGameState.Reason.WIN_GAME, 0f);
        PacketEvents.getAPI().getPlayerManager().sendPacket(target, wrapper);
    }

    @Command(names = "tp", weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void teleport(Player sender, @Param(name = "player") Player target,
                         @Param(name = "joueur2", baseValue = " ", completePlayers = true) String target2Name) {
        if (target2Name.isBlank()) {
            sender.sendMessage(CC.prefix("§fTéléportation sur §a" + target.getName() + "§f.", CC.AKIRA_PREFIX));
            sender.teleport(target);
            return;
        }

        Player target2 = Bukkit.getPlayer(target2Name);
        if (target2 == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §4" + target2Name + "§c n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        if (sender.equals(target)) {
            sender.sendMessage(CC.prefix("Téléportation sur §a" + target2.getName() + "§f.", CC.AKIRA_PREFIX));
        } else {
            sender.sendMessage(CC.prefix("§fTéléportation de §a" + target.getName() + "§f sur §a" + target2.getName() + "§f.", CC.AKIRA_PREFIX));
        }
        target.teleport(target2);
    }

    @Command(names = "tpallhere", weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void teleportAllHere(Player sender) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.equals(sender)) {
                continue;
            }

            player.teleport(sender);
        }

        sender.sendMessage(CC.prefix("§bTéléportation§f de tous les joueurs sur ta §aposition§f.", CC.AKIRA_PREFIX));
    }

    @Command(names = "setblock", weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void setBlock(Player sender, @Param(name = "material") Material material, @Param(name = "data", baseValue = "0") int data) {
        String internalName;
        try {
            internalName = MaterialType.getItemInternalName(material);
        } catch (Exception e) {
            sender.sendMessage(CC.prefix("§cImpossible de trouver cet item.", CC.AKIRA_PREFIX));
            return;
        }

        if (internalName == null) {
            sender.sendMessage(CC.prefix("§cL'item §4" + material + "§c n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        if (!material.isBlock() && material != Material.AIR) {
            sender.sendMessage(CC.prefix("§cL'item §4" + internalName + "§c n'est pas un bloc.", CC.AKIRA_PREFIX));
            return;
        }

        sender.getWorld().getBlockAt(sender.getLocation()).setTypeIdAndData(material.getId(), (byte) data, true);
        sender.sendMessage(CC.prefix("§fTu as §bdéfini§f le bloc §6" + internalName + " §fà votre position.", CC.AKIRA_PREFIX));
    }

    @Command(names = "more", weight = RankWeight.RESP, privateUnlock = true)
    public void more(Player sender) {
        if (sender.getItemInHand() == null) {
            sender.sendMessage(CC.prefix("§cTu n'as pas d'item en main.", CC.AKIRA_PREFIX));
            return;
        }

        ItemStack itemStack = new ItemBuilder(sender.getItemInHand()).setAmount(127).toItemStack();
        sender.setItemInHand(itemStack);
        sender.sendMessage(CC.prefix("§fL'item dans ta main a désormais une quantité de §b127§f.", CC.AKIRA_PREFIX));
    }

    @Command(names = "give", weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void giveItem(Player sender, @Param(name = "player") Player target, @Param(name = "material") Material material,
                         @Param(name = "amount", baseValue = "1") int amount, @Param(name = "data", baseValue = "0") int data) {
        ItemStack item = new ItemStack(material, amount, (short) data);
        String internalName = MaterialType.getItemInternalName(material);
        if (internalName == null) {
            sender.sendMessage(CC.prefix("§cL'item §4" + material + "§c n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        TextComponent textComponent = new TextComponent(CC.prefix("§fTu as donné l'item §6" + internalName +
                " §fau joueur §b" + target.getName() + "§f.", CC.AKIRA_PREFIX));
        HoverEvent hoverEvent = new HoverEvent(HoverEvent.Action.SHOW_ITEM, new BaseComponent[]{
                new TextComponent(CraftItemStack.asNMSCopy(item).save(new NBTTagCompound()).toString())
        });
        textComponent.setHoverEvent(hoverEvent);

        target.getInventory().addItem(new ItemStack(material, amount, (short) data));

        sender.spigot().sendMessage(textComponent);
    }

    @Command(names = "tppos", description = "Se téléporter dans un monde à une position", weight = RankWeight.ADMIN, privateUnlock = true)
    public void teleportToWorld(Player player, @Param(name = "x") float x, @Param(name = "y") float y, @Param(name = "z") float z) {
        player.teleport(new Location(player.getWorld(), x, y, z));

        int intX = (int) x;
        int intY = (int) y;
        int intZ = (int) z;

        player.sendMessage(CC.prefix("Téléportation aux coordonnées §b" + intX + "§f, §b" + intY + "§f, §b" + intZ + "§f.", CC.AKIRA_PREFIX));
    }

    @Command(names = {"tphere", "s"}, weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void teleportHere(Player sender, @Param(name = "player") Player target) {
        sender.sendMessage(CC.prefix("§fTéléportation de §b" + target.getName() + "§f sur ta position.", CC.AKIRA_PREFIX));

        target.teleport(sender);
    }

    @Command(names = {"playsound"}, weight = RankWeight.MOD_TEST)
    public void playSound(Player sender, @Param(name = "sound") Sound sound, @Param(name = "volume", baseValue = "1") float volume,
                          @Param(name = "pitch", baseValue = "1") float pitch) {
        sender.playSound(sender.getLocation(), sound, volume, pitch);
    }

    @Command(names = "rename", weight = RankWeight.RESP, privateUnlock = true)
    public void rename(Player sender, @Param(name = "name", wildcard = true) String name) {
        if (sender.getItemInHand() == null) {
            sender.sendMessage(CC.prefix("§cTu n'as pas d'item en main.", CC.AKIRA_PREFIX));
            return;
        }

        name = ChatColor.translateAlternateColorCodes('&', name);
        ItemBuilder builder = new ItemBuilder(sender.getItemInHand());
        builder.setName(name);
        sender.setItemInHand(builder.toItemStack());

        sender.sendMessage(CC.prefix("§fTu as renommé l'item de ta main en §6" + name + "§f.", CC.AKIRA_PREFIX));
    }

    @Command(names = {"effect"}, weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void effect(Player sender, @Param(name = "player") Player target, @Param(name = "effect") PotionEffectType effectType,
                       @Param(name = "secondes") int seconds, @Param(name = "niveau", baseValue = "0") int level,
                       @Param(name = "particules", baseValue = "true") boolean particles) {
        target.removePotionEffect(effectType);
        target.addPotionEffect(new PotionEffect(effectType, seconds * 20, level, false, particles));

        sender.sendMessage(CC.prefix("§fTu as ajouté l'effet §6" + EffectUtils.TYPE_TO_NAME.get(effectType) +
                "§f à §b" + target.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @Command(names = {"clear"}, weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void clear(Player sender, @Param(name = "player") Player target, @Param(name = "item", baseValue = "minecraft:air") Material material) {
        if (material == Material.AIR) {
            target.getInventory().clear();
            target.getInventory().setArmorContents(null);
        } else {
            target.getInventory().remove(material);
        }

        if (material == Material.AIR) {
            sender.sendMessage(CC.prefix("§fL'inventaire de §b" + target.getName() + "§fa été §cclear§f.", CC.AKIRA_PREFIX));
        } else {
            sender.sendMessage(CC.prefix("§fTu as §cretirée§f les items §7'§6" + MaterialType.getItemInternalName(material) +
                    "§7' §fde l'inventaire de §a" + target.getName() + "§f.", CC.AKIRA_PREFIX));
        }
    }

    @Command(names = {"enchant"}, weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void enchant(Player sender, @Param(name = "player") Player target, @Param(name = "enchantement") Enchantment enchantment,
                        @Param(name = "niveau", baseValue = "1") int level) {
        if (target.getItemInHand() == null) {
            sender.sendMessage(CC.prefix("§cLe joueur n'a pas d'item en main.", CC.AKIRA_PREFIX));
            return;
        }

        ItemBuilder builder = new ItemBuilder(target.getItemInHand());
        builder.removeEnchantment(enchantment);
        builder.addEnchant(enchantment, level);
        target.setItemInHand(builder.toItemStack());

        sender.sendMessage(CC.prefix("§fTu as ajouté l'enchantement §6" + EnchantType.TYPE_TO_NAME.get(enchantment) +
                "§f à l'item de §a" + target.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @Command(names = "removenear", weight = RankWeight.ADMIN)
    public void removeNear(Player sender, @Param(name = "radius", baseValue = "5") int radius) {
        Cuboid cuboid = new Cuboid(sender.getLocation().add(-radius, -radius, -radius), sender.getLocation().add(radius, radius, radius));
        for (BlockLocation blockLocation : cuboid.getBlockList()) {
            if (blockLocation.getY() > 255 || blockLocation.getY() < 0) {
                continue;
            }
            Block block = blockLocation.getBlock();
            block.setType(Material.AIR);
        }
        sender.sendMessage(CC.prefix("§fTu as §cretiré§f les blocs dans un rayon de §6" + radius + "§f.", CC.AKIRA_PREFIX));
    }

    @Command(names = {"setbiome"}, weight = RankWeight.ADMIN)
    public void setBiome(Player sender, @Param(name = "biome") String biomeName, @Param(name = "radius", baseValue = "0") int radius) {
        Biome biome = Biome.valueOf(biomeName);
        Cuboid cuboid = new Cuboid(sender.getLocation().add(-radius, 0, -radius), sender.getLocation().add(radius, 0, radius));
        for (BlockLocation blockLocation : cuboid.getBlockList()) {
            Block block = blockLocation.getBlock();
            block.setBiome(biome);
        }
        sender.sendMessage(CC.prefix("§fTu as défini le biome du rayon en §6" + biome.name() + "§f.", CC.AKIRA_PREFIX));
    }

    @Command(names = {"paste"}, weight = RankWeight.ADMIN)
    public void paste(Player sender, @Param(name = "schematic") String name, @Param(name = "async", baseValue = "true") boolean async) {
        File file = new File(bukkitEngine.getPlugin().getDataFolder(), "schematics/" + name + ".schematic");
        Schematic schematic = new Schematic(file, async);

        schematic.paste(sender.getLocation(), true);
    }

    @Command(names = {"gamemode", "gm"}, weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void changeGameMode(Player sender,
                               @Param(name = "gamemode") GameMode gameMode,
                               @Param(name = "player", baseValue = "self") Player target) {
        target.setGameMode(gameMode);
        if (!target.equals(sender)) {
            target.sendMessage(CC.prefix("§fChangement de ton gamemode en §6" + getNiceGameModeName(gameMode) + "§f.", CC.AKIRA_PREFIX));
        }
        sender.sendMessage(CC.prefix("§a" + target.getName() + "§f est désormais en gamemode §6" + getNiceGameModeName(gameMode) + "§f.", CC.AKIRA_PREFIX));
    }

    private String getNiceGameModeName(GameMode gameMode) {
        return switch (gameMode) {
            case CREATIVE -> "Créatif";
            case SURVIVAL -> "Survie";
            case ADVENTURE -> "Aventure";
            case SPECTATOR -> "Spectateur";
        };
    }

    @Command(names = "setmaxplayers", weight = RankWeight.ADMIN)
    public void setMaxPlayers(Player player, @Param(name = "nombre") int maxPlayers) {
        Bukkit.getServer().setMaxPlayers(maxPlayers);
        player.sendMessage(CC.prefix("§fTu as défini le nombre de joueurs maximum à §b" + maxPlayers + "§f.", CC.AKIRA_PREFIX));
    }
}
