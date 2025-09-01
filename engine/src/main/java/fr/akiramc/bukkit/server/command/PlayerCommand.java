package fr.akiramc.bukkit.server.command;

import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.module.transfer.TransferModule;
import com.lunarclient.apollo.module.transfer.TransferResponse;
import com.lunarclient.apollo.player.ApolloPlayer;
import com.lunarclient.apollo.player.ApolloPlayerManager;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@MainCommand(names = "player", displayName = "Gestion du Joueur", helpCommand = "help", weight = RankWeight.RESP, keyDescription = true)
public class PlayerCommand {

    private final BukkitEngine bukkitEngine;

    @SubCommand(names = "setmaxhealth", weight = RankWeight.SENIOR_MOD, description = "set_max_health", priority = 1)
    public void setMaxHealth(CommandSender sender, @Param(name = "player") Player target, @Param(name = "health") double maxHealth) {
        target.setMaxHealth(maxHealth);
        if (sender instanceof Player player) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_action_success", target.getName()));
        }
    }

    @SubCommand(names = "sethealth", weight = RankWeight.SENIOR_MOD, description = "set_health", priority = 2)
    public void setHealth(CommandSender sender, @Param(name = "player") Player target, @Param(name = "health") double health) {
        target.setHealth(Math.min(health, target.getMaxHealth()));
        if (sender instanceof Player player) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_action_success", target.getName()));
        }
    }

    @SubCommand(names = "setfood", weight = RankWeight.SENIOR_MOD, description = "set_food", priority = 3)
    public void setFood(CommandSender sender, @Param(name = "player") Player target, @Param(name = "food") int food) {
        target.setFoodLevel(Math.min(food, 20));
        if (sender instanceof Player player) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_action_success", target.getName()));
        }
    }

    @SubCommand(names = "setexp", weight = RankWeight.SENIOR_MOD, description = "set_experience", priority = 4)
    public void setExp(CommandSender sender, @Param(name = "player") Player target, @Param(name = "exp") float exp) {
        target.setExp(exp);
        if (sender instanceof Player player) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_action_success", target.getName()));
        }
    }

    @SubCommand(names = "setlevel", weight = RankWeight.SENIOR_MOD, description = "set_level", priority = 5)
    public void setLevel(CommandSender sender, @Param(name = "player") Player target, @Param(name = "level") int level) {
        target.setLevel(level);
        if (sender instanceof Player player) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_action_success", target.getName()));
        }
    }

    @SubCommand(names = "setfly", weight = RankWeight.SENIOR_MOD, description = "set_fly", priority = 6)
    public void setFly(CommandSender sender, @Param(name = "player") Player target, @Param(name = "fly") boolean fly) {
        target.setAllowFlight(fly);
        if (sender instanceof Player player) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_action_success", target.getName()));
        }
    }

    @SubCommand(names = "setallowflight", weight = RankWeight.SENIOR_MOD, description = "set_allow_flight", priority = 7)
    public void setAllowFlight(CommandSender sender, @Param(name = "player") Player target, @Param(name = "fly") boolean fly) {
        target.setAllowFlight(fly);
        if (sender instanceof Player player) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_action_success", target.getName()));
        }
    }

    @SubCommand(names = "setflyspeed", weight = RankWeight.SENIOR_MOD, description = "set_fly_speed", priority = 8)
    public void setFlySpeed(CommandSender sender, @Param(name = "player") Player target, @Param(name = "flyspeed") float flySpeed) {
        target.setFlySpeed(flySpeed);
        if (sender instanceof Player player) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_action_success", target.getName()));
        }
    }

    @SubCommand(names = "setwalkspeed", weight = RankWeight.SENIOR_MOD, description = "set_walk_speed", priority = 9)
    public void setWalkSpeed(CommandSender sender, @Param(name = "player") Player target, @Param(name = "walkspeed") float walkSpeed) {
        target.setWalkSpeed(walkSpeed);
        if (sender instanceof Player player) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_action_success", target.getName()));
        }
    }

    @SubCommand(names = "setfireticks", weight = RankWeight.SENIOR_MOD, description = "set_fire_ticks", priority = 15)
    public void setFireTicks(CommandSender sender, @Param(name = "player") Player target, @Param(name = "fireticks") int fireTicks) {
        target.setFireTicks(fireTicks);
        if (sender instanceof Player player) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_action_success", target.getName()));
        }
    }

    @SubCommand(names = "getmetadata", weight = RankWeight.SENIOR_MOD, description = "get_metadata", priority = 20)
    public void getMetadata(CommandSender sender, @Param(name = "key") String key, @Param(name = "player", baseValue = "self") Player target) {
        List<MetadataValue> metadata = target.getMetadata(key);
        for (MetadataValue value : metadata) {
            if (sender instanceof Player player) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_action_success", target.getName()));
            }
        }
    }

    @SubCommand(names = "setmetadata", weight = RankWeight.SENIOR_MOD, description = "set_metadata", priority = 21)
    public void setMetadata(CommandSender sender, @Param(name = "player") Player target, @Param(name = "metadata") String metadata, @Param(name = "value", wildcard = true) String value) {
        target.setMetadata(metadata, new FixedMetadataValue(bukkitEngine, value));
        if (sender instanceof Player player) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_action_success", target.getName()));
        }
    }

    @SubCommand(names = "removemetadata", weight = RankWeight.SENIOR_MOD, description = "remove_metadata", priority = 22)
    public void removeMetadata(CommandSender sender, @Param(name = "player") Player target, @Param(name = "metadata") String metadata) {
        for (MetadataValue value : target.getMetadata(metadata)) {
            target.removeMetadata(metadata, value.getOwningPlugin());
        }
        if (sender instanceof Player player) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_action_success", target.getName()));
        }
    }

    @SubCommand(names = "performcommand", weight = RankWeight.SENIOR_MOD, description = "dispatch_command", priority = 24)
    public void dispatchCommand(CommandSender sender, @Param(name = "player") Player target, @Param(name = "command", wildcard = true) String command) {
        target.performCommand(command);
        if (sender instanceof Player player) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_action_success", target.getName()));
        }
    }

    @SubCommand(names = "hide", weight = RankWeight.SENIOR_MOD, description = "hide", priority = 25)
    public void hide(CommandSender sender, @Param(name = "player") Player player, @Param(name = "target", baseValue = "self") Player target) {
        player.hidePlayer(target);
        if (sender instanceof Player player1) {
            player1.sendMessage(CC.translate(CC.AKIRA_PREFIX, player1, "player_action_success", target.getName()));
        }
    }

    @SubCommand(names = "show", weight = RankWeight.SENIOR_MOD, description = "show", priority = 26)
    public void show(CommandSender sender, @Param(name = "player") Player player, @Param(name = "target", baseValue = "self") Player target) {
        player.showPlayer(target);
        if (sender instanceof Player player1) {
            player1.sendMessage(CC.translate(CC.AKIRA_PREFIX, player1, "player_action_success", target.getName()));
        }
    }

    @SubCommand(names = "transfer", weight = RankWeight.SENIOR_MOD, description = "transfer", priority = 28)
    public void transfer(CommandSender sender, @Param(name = "joueur") Player target, @Param(name = "serveur") String server) {
        ApolloPlayerManager playerManager = Apollo.getPlayerManager();

        Optional<ApolloPlayer> optionalPlayer = playerManager.getPlayer(target.getUniqueId());

        if (optionalPlayer.isEmpty()) {
            if (sender instanceof Player player) {
                player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_transfer_not_lc", target.getName()));
            }
            return;
        }

        if (sender instanceof Player player) {
            player.sendMessage(CC.translate(CC.AKIRA_PREFIX, player, "player_transfer_success", target.getName(), server));
        }
        TransferModule transferModule = Apollo.getModuleManager().getModule(TransferModule.class);
        transferModule.transfer(optionalPlayer.get(), server);
    }
}
