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
import fr.akiramc.bukkit.util.EffectUtils;
import fr.akiramc.bukkit.util.block.BlockUtils;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.bukkit.util.particle.ParticleEffect;
import fr.akiramc.bukkit.util.schematics.Schematic;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.minecraft.server.v1_8_R3.NBTTagCompound;
import org.bukkit.*;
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
    public void teleport(Player sender, @Param(name = "joueur") Player target,
                         @Param(name = "joueur2", baseValue = " ", completePlayers = true) String target2Name) {
        if (target2Name.isBlank()) {
            sender.sendMessage(CC.prefix("§fVous avez été téléporté à §a" + target.getName() + "§f."));
            sender.teleport(target);
            return;
        }

        Player target2 = Bukkit.getPlayer(target2Name);
        if (target2 == null) {
            sender.sendMessage(CC.error("§cLe joueur §4" + target2Name + "§c n'existe pas."));
            return;
        }

        if (sender.equals(target)) {
            sender.sendMessage(CC.prefix("Vous vous êtes téléporté à §a" + target2.getName() + "§f."));
        } else {
            sender.sendMessage(CC.prefix("§fVous avez téléporté §a" + target.getName() + "§f à §a" + target2.getName() + "§f."));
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

        sender.sendMessage(CC.prefix("§fVous avez §atéléporté§f tous les joueurs à §bvous§f."));
    }

    @Command(names = "setblock", weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void setBlock(Player sender, @Param(name = "material") Material material, @Param(name = "data", baseValue = "0") int data) {
        String internalName = MaterialType.getItemInternalName(material);
        if (internalName == null) {
            sender.sendMessage(CC.error("§cL'item §4" + material + "§c n'existe pas."));
            return;
        }

        if (!material.isBlock() && material != Material.AIR) {
            sender.sendMessage(CC.error("§cL'item §4" + internalName + "§c n'est pas un bloc."));
            return;
        }

        sender.getWorld().getBlockAt(sender.getLocation()).setTypeIdAndData(material.getId(), (byte) data, true);
        sender.sendMessage(CC.prefix("§fVous avez placé le bloc §e" + internalName +
                " §fà votre position."));
    }

    @Command(names = "more", weight = RankWeight.RESP, privateUnlock = true)
    public void more(Player sender) {
        if (sender.getItemInHand() == null) {
            sender.sendMessage(CC.error("§cVous n'avez pas d'item en main."));
            return;
        }

        ItemStack itemStack = new ItemBuilder(sender.getItemInHand()).setAmount(127).toItemStack();
        sender.setItemInHand(itemStack);
        sender.sendMessage(CC.prefix("§fVous avez reçu §a127 §fitems."));
    }

    @Command(names = "give", weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void giveItem(Player sender, @Param(name = "player") Player target, @Param(name = "material") Material material,
                         @Param(name = "amount", baseValue = "1") int amount, @Param(name = "data", baseValue = "0") int data) {
        ItemStack item = new ItemStack(material, amount, (short) data);
        String internalName = MaterialType.getItemInternalName(material);
        if (internalName == null) {
            sender.sendMessage(CC.error("§cL'item §4" + material + "§c n'existe pas."));
            return;
        }

        TextComponent textComponent = new TextComponent(CC.prefix("§fVous avez donné l'item §e" + internalName +
                " §fau joueur §a" + target.getName() + "§f."));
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
        player.sendMessage(CC.prefix("Vous avez été téléporté dans le monde §e" + player.getWorld().getName() + "§f."));
    }

    @Command(names = {"tphere", "s"}, weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void teleportHere(Player sender, @Param(name = "joueur") Player target) {
        sender.sendMessage(CC.prefix("§fVous avez téléporté §a" + target.getName() + "§f à vous."));

        target.teleport(sender);
    }

    @Command(names = {"playsound"}, weight = RankWeight.MOD_TEST)
    public void playSound(Player sender, @Param(name = "sound") Sound sound, @Param(name = "volume", baseValue = "1") float volume,
                          @Param(name = "pitch", baseValue = "1") float pitch) {
        sender.playSound(sender.getLocation(), sound, volume, pitch);
    }

    @Command(names = {"particle"}, weight = RankWeight.MOD_TEST)
    public void spawnParticle(Player sender,
                              @Param(name = "particle") ParticleEffect particle,
                              @Param(name = "offsetX", baseValue = "0") float offsetX,
                              @Param(name = "offsetY", baseValue = "0") float offsetY,
                              @Param(name = "offsetZ", baseValue = "0") float offsetZ,
                              @Param(name = "speed", baseValue = "0") float speed,
                              @Param(name = "count", baseValue = "1") int count) {
        particle.display(offsetX, offsetY, offsetZ, speed, count, sender.getLocation());
    }

    @Command(names = "rename", weight = RankWeight.RESP, privateUnlock = true)
    public void rename(Player sender, @Param(name = "name", wildcard = true) String name) {
        if (sender.getItemInHand() == null) {
            sender.sendMessage(CC.error("§cVous n'avez pas d'item en main."));
            return;
        }

        name = ChatColor.translateAlternateColorCodes('&', name);
        ItemBuilder builder = new ItemBuilder(sender.getItemInHand());
        builder.setName(name);
        sender.setItemInHand(builder.toItemStack());

        sender.sendMessage(CC.prefix("§fVous avez renommé l'item en §a" + name + "§f."));
    }

    @Command(names = {"effect"}, weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void effect(Player sender, @Param(name = "joueur") Player target, @Param(name = "effect") PotionEffectType effectType,
                       @Param(name = "secondes") int seconds, @Param(name = "niveau", baseValue = "0") int level,
                       @Param(name = "particules", baseValue = "true") boolean particles) {
        target.removePotionEffect(effectType);
        target.addPotionEffect(new PotionEffect(effectType, seconds * 20, level, false, particles));

        sender.sendMessage(CC.prefix("§fVous avez ajouté l'effet §a" + EffectUtils.TYPE_TO_NAME.get(effectType) +
                "§f à §a" + target.getName() + "§f."));
    }

    @Command(names = {"clear"}, weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void clear(Player sender, @Param(name = "joueur") Player target, @Param(name = "item", baseValue = "minecraft:air") Material material) {
        if (material == Material.AIR) {
            target.getInventory().clear();
            target.getInventory().setArmorContents(null);
        } else {
            target.getInventory().remove(material);
        }

        if (material == Material.AIR) {
            sender.sendMessage(CC.prefix("§fVous avez vidé l'inventaire de §a" + target.getName() + "§f."));
        } else {
            sender.sendMessage(CC.prefix("§fVous avez retiré les items §a" + MaterialType.getItemInternalName(material) +
                    " §fde l'inventaire de §a" + target.getName() + "§f."));
        }
    }

    @Command(names = {"enchant"}, weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void enchant(Player sender, @Param(name = "joueur") Player target, @Param(name = "enchantement") Enchantment enchantment,
                        @Param(name = "niveau", baseValue = "1") int level) {
        if (target.getItemInHand() == null) {
            sender.sendMessage(CC.error("§cLe joueur n'a pas d'item en main."));
            return;
        }

        ItemBuilder builder = new ItemBuilder(target.getItemInHand());
        builder.removeEnchantment(enchantment);
        builder.addEnchant(enchantment, level);
        target.setItemInHand(builder.toItemStack());

        sender.sendMessage(CC.prefix("§fVous avez ajouté l'enchantement §a" + EnchantType.TYPE_TO_NAME.get(enchantment) +
                "§f à l'item de §a" + target.getName() + "§f."));
    }

    @Command(names = {"paste"}, weight = RankWeight.RESP)
    public void paste(Player sender, @Param(name = "schematic") String name, @Param(name = "async", baseValue = "true") boolean async) {
        File file = new File(bukkitEngine.getPlugin().getDataFolder(), "schematics/" + name + ".schematic");
        Schematic schematic = new Schematic(file, async);

        schematic.paste(sender.getLocation(), true);
    }

    @Command(names = {"removenear"}, weight = RankWeight.RESP)
    public void paste(Player sender, @Param(name = "size") int size) {
        long start = System.currentTimeMillis();
        BukkitAPI.getExecutorService().execute(() -> {
            int playerX = sender.getLocation().getBlockX();
            int playerY = sender.getLocation().getBlockY();
            int playerZ = sender.getLocation().getBlockZ();
            World world = sender.getWorld();
            int count = 0;

            for (int x = playerX - size; x < playerX + size; x++) {
                for (int z = playerZ - size; z < playerZ + size; z++) {
                    int y = playerY - size;
                    if (y < 0) {
                        y = 0;
                    } else if (y > 255) {
                        sender.sendMessage(CC.prefix("§4Erreur: §cY est supérieur à 255."));
                        return;
                    }

                    while (y < playerY + size && y < 255) {
                        Block block = world.getBlockAt(x, y, z);
                        Material material = block.getType();
                        if (material.name().contains("SIGN") || material == Material.MOB_SPAWNER) {
                            Bukkit.getScheduler().runTask(bukkitEngine, () -> block.setType(Material.AIR));
                        } else {
                            BlockUtils.setBlockInNativeDataPalette(world, x, y, z, 0, (byte) 0);
                        }

                        y++;
                        count++;

                        if (count % 500000 == 0) {
                            sender.sendMessage(" §8» §fReplaced §a" + count + " §fblocks so far.");
                        }
                    }
                }
            }

            sender.sendMessage(CC.prefix("§aSuppression §fdes blocks autour de vous terminée. §8(§7" + size + "x§8) §7("
                    + (System.currentTimeMillis() - start) + "ms)"));
        });
    }

    @Command(names = {"gamemode", "gm"}, weight = RankWeight.MOD_TEST, privateUnlock = true)
    public void changeGameMode(Player sender,
                               @Param(name = "gamemode") GameMode gameMode,
                               @Param(name = "player", baseValue = "self") Player target) {
        target.setGameMode(gameMode);
        if (!target.equals(sender)) {
            target.sendMessage(CC.prefix("§fVous êtes désormais en gamemode §a" + getNiceGameModeName(gameMode) + "§f."));
            sender.sendMessage(CC.prefix("§fVous avez mis §a" + target.getName() + "§f en gamemode §a" + getNiceGameModeName(gameMode) + "§f."));
        } else {
            sender.sendMessage(CC.prefix("§fVous avez mis §a" + target.getName() + "§f en gamemode §a" + getNiceGameModeName(gameMode) + "§f."));
        }

    }

    private String getNiceGameModeName(GameMode gameMode) {
        return switch (gameMode) {
            case CREATIVE -> "Créatif";
            case SURVIVAL -> "Survie";
            case ADVENTURE -> "Aventure";
            case SPECTATOR -> "Spectateur";
        };
    }
}
