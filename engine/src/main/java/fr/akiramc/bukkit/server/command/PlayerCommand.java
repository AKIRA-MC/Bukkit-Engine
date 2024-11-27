package fr.akiramc.bukkit.server.command;

import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.module.transfer.TransferModule;
import com.lunarclient.apollo.module.transfer.TransferRequest;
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
import org.bukkit.metadata.Metadatable;

import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
@MainCommand(names = "player", displayName = "Gestion du Joueur", helpCommand = "help", weight = RankWeight.RESP)
public class PlayerCommand {

    private final BukkitEngine bukkitEngine;

    @SubCommand(names = "setmaxhealth", weight = RankWeight.RESP, description = "Définir la santé maximale d'un joueur", priority = 1)
    public void setMaxHealth(CommandSender sender, @Param(name = "player") Player target, @Param(name = "health") double maxHealth) {
        target.setMaxHealth(maxHealth);
        sender.sendMessage(CC.prefix("Le joueur §a" + target.getName() + "§f possède maintenant §6" + maxHealth + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "sethealth", weight = RankWeight.RESP, description = "Définir la santé d'un joueur", priority = 2)
    public void setHealth(CommandSender sender, @Param(name = "player") Player target, @Param(name = "health") double health) {
        target.setHealth(Math.min(health, target.getMaxHealth()));
        sender.sendMessage(CC.prefix("Tu as mis la vie de §a" + target.getName() + "§f à §6" + target.getHealth() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setfood", weight = RankWeight.RESP, description = "Définir la nourriture d'un joueur", priority = 3)
    public void setFood(CommandSender sender, @Param(name = "player") Player target, @Param(name = "food") int food) {
        target.setFoodLevel(Math.min(food, 20));
        sender.sendMessage(CC.prefix("Tu as mis la nourriture de §a" + target.getName() + "§f à §6" + target.getFoodLevel() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setexp", weight = RankWeight.RESP, description = "Définir l'expérience d'un joueur", priority = 4)
    public void setExp(CommandSender sender, @Param(name = "player") Player target, @Param(name = "exp") float exp) {
        target.setExp(exp);
        sender.sendMessage(CC.prefix("Tu as mis l'expérience de §a" + target.getName() + "§f à §6" + target.getExp() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setlevel", weight = RankWeight.RESP, description = "Définir le niveau d'un joueur", priority = 5)
    public void setLevel(CommandSender sender, @Param(name = "player") Player target, @Param(name = "level") int level) {
        target.setLevel(level);
        sender.sendMessage(CC.prefix("Tu as mis le niveau de §a" + target.getName() + "§f à §6" + target.getLevel() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setfly", weight = RankWeight.RESP, description = "Définir le vol d'un joueur", priority = 6)
    public void setFly(CommandSender sender, @Param(name = "player") Player target, @Param(name = "fly") boolean fly) {
        target.setAllowFlight(fly);
        sender.sendMessage(CC.prefix("Tu as mis le vol de §a" + target.getName() + "§f à §6" + target.getAllowFlight() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setallowflight", weight = RankWeight.RESP, description = "Définir le vol d'un joueur", priority = 7)
    public void setAllowFlight(CommandSender sender, @Param(name = "player") Player target, @Param(name = "fly") boolean fly) {
        target.setAllowFlight(fly);
        sender.sendMessage(CC.prefix("Tu as mis le vol de §a" + target.getName() + "§f à §6" + target.getAllowFlight() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setflyspeed", weight = RankWeight.RESP, description = "Définir la vitesse de vol d'un joueur", priority = 8)
    public void setFlySpeed(CommandSender sender, @Param(name = "player") Player target, @Param(name = "flyspeed") float flySpeed) {
        target.setFlySpeed(flySpeed);
        sender.sendMessage(CC.prefix("Tu as mis la vitesse de vol de §a" + target.getName() + "§f à §6" + target.getFlySpeed() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setwalkspeed", weight = RankWeight.RESP, description = "Définir la vitesse de marche d'un joueur", priority = 9)
    public void setWalkSpeed(CommandSender sender, @Param(name = "player") Player target, @Param(name = "walkspeed") float walkSpeed) {
        target.setWalkSpeed(walkSpeed);
        sender.sendMessage(CC.prefix("Tu as mis la vitesse de marche de §a" + target.getName() + "§f à §6" + target.getWalkSpeed() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "sethealthscaled", weight = RankWeight.RESP, description = "Définir la santé échelonnée d'un joueur", priority = 10)
    public void setHealthScaled(CommandSender sender, @Param(name = "player") Player target, @Param(name = "healthscaled") boolean healthScaled) {
        target.setHealthScaled(healthScaled);
        sender.sendMessage(CC.prefix("Tu as mis la santé échelonnée de §a" + target.getName() + "§f à §6" + target.isHealthScaled() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "sethealthscale", weight = RankWeight.RESP, description = "Définir l'échelle de santé d'un joueur", priority = 11)
    public void setHealthScale(CommandSender sender, @Param(name = "player") Player target, @Param(name = "healthscale") double healthScale) {
        target.setHealthScale(healthScale);
        sender.sendMessage(CC.prefix("Tu as mis l'échelle de santé de §a" + target.getName() + "§f à §6" + target.getHealthScale() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setmaxair", weight = RankWeight.RESP, description = "Définir l'air maximum d'un joueur", priority = 12)
    public void setMaxAir(CommandSender sender, @Param(name = "player") Player target, @Param(name = "maxair") int maxAir) {
        target.setMaximumAir(maxAir);
        sender.sendMessage(CC.prefix("Tu as mis l'air maximum de §a" + target.getName() + "§f à §6" + target.getMaximumAir() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setair", weight = RankWeight.RESP, description = "Définir l'air restant d'un joueur", priority = 13)
    public void setAir(CommandSender sender, @Param(name = "player") Player target, @Param(name = "air") int air) {
        target.setRemainingAir(air);
        sender.sendMessage(CC.prefix("Tu as mis l'air restant de §a" + target.getName() + "§f à §6" + target.getRemainingAir() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setmaxfireticks", weight = RankWeight.RESP, description = "Définir les ticks de feu maximum d'un joueur", priority = 14)
    public void setMaxFireTicks(CommandSender sender, @Param(name = "player") Player target, @Param(name = "maxfireticks") int maxFireTicks) {
        target.setMaximumNoDamageTicks(maxFireTicks);
        sender.sendMessage(CC.prefix("Tu as mis les ticks de feu maximum de §a" + target.getName() + "§f à §6" + target.getMaximumNoDamageTicks() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setfireticks", weight = RankWeight.RESP, description = "Définir les ticks de feu d'un joueur", priority = 15)
    public void setFireTicks(CommandSender sender, @Param(name = "player") Player target, @Param(name = "fireticks") int fireTicks) {
        target.setFireTicks(fireTicks);
        sender.sendMessage(CC.prefix("Tu as mis les ticks de feu de §a" + target.getName() + "§f à §6" + target.getFireTicks() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setmaxnodedamageticks", weight = RankWeight.RESP, description = "Définir les ticks de non-dégâts maximum d'un joueur", priority = 16)
    public void setMaxNoDamageTicks(CommandSender sender, @Param(name = "player") Player target, @Param(name = "maxnodedamageticks") int maxNoDamageTicks) {
        target.setMaximumNoDamageTicks(maxNoDamageTicks);
        sender.sendMessage(CC.prefix("Tu as mis les ticks de non-dégâts maximum de §a" + target.getName() + "§f à §6" + target.getMaximumNoDamageTicks() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setnodedamageticks", weight = RankWeight.RESP, description = "Définir les ticks de non-dégâts d'un joueur", priority = 17)
    public void setNoDamageTicks(CommandSender sender, @Param(name = "player") Player target, @Param(name = "nodedamageticks") int noDamageTicks) {
        target.setNoDamageTicks(noDamageTicks);
        sender.sendMessage(CC.prefix("Tu as mis les ticks de non-dégâts de §a" + target.getName() + "§f à §6" + target.getNoDamageTicks() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setmaxnodedamagetime", weight = RankWeight.RESP, description = "Définir le temps de non-dégâts maximum d'un joueur", priority = 18)
    public void setMaxNoDamageTime(CommandSender sender, @Param(name = "player") Player target, @Param(name = "maxnodedamagetime") int maxNoDamageTime) {
        target.setMaximumNoDamageTicks(maxNoDamageTime);
        sender.sendMessage(CC.prefix("Tu as mis le temps de non-dégâts maximum de §a" + target.getName() + "§f à §6" + target.getMaximumNoDamageTicks() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setnodedamagetime", weight = RankWeight.RESP, description = "Définir le temps de non-dégâts d'un joueur", priority = 19)
    public void setNoDamageTime(CommandSender sender, @Param(name = "player") Player target, @Param(name = "nodedamagetime") int noDamageTime) {
        target.setNoDamageTicks(noDamageTime);
        sender.sendMessage(CC.prefix("Tu as mis le temps de non-dégâts de §a" + target.getName() + "§f à §6" + target.getNoDamageTicks() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "getmetadata", weight = RankWeight.RESP, description = "Récupérer les metadata d'un joueur", priority = 20)
    public void getMetadata(CommandSender sender, @Param(name = "key") String key, @Param(name = "player", baseValue = "self") Player target) {
        List<MetadataValue> metadata = target.getMetadata(key);
        for (MetadataValue value : metadata) {
            sender.sendMessage(CC.prefix("Metadata: " + value.getOwningPlugin().getName() + " - " + value.asString(), CC.AKIRA_PREFIX));
        }
    }

    @SubCommand(names = "setmetadata", weight = RankWeight.RESP, description = "Définir une metadata d'un joueur", priority = 21)
    public void setMetadata(CommandSender sender, @Param(name = "player") Player target, @Param(name = "metadata") String metadata, @Param(name = "value", wildcard = true) String value) {
        target.setMetadata(metadata, new FixedMetadataValue(bukkitEngine, value));
        sender.sendMessage(CC.prefix("Tu as mis la metadata §a" + metadata + "§f à §6" + value + "§f pour §a" + target.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "removemetadata", weight = RankWeight.RESP, description = "Supprimer une metadata d'un joueur", priority = 22)
    public void removeMetadata(CommandSender sender, @Param(name = "player") Player target, @Param(name = "metadata") String metadata) {
        if (!target.hasMetadata(metadata)) {
            sender.sendMessage(CC.prefix("Le joueur §a" + target.getName() + "§f n'a pas la metadata §6" + metadata + "§f.", CC.AKIRA_PREFIX));
            return;
        }
        for (MetadataValue value : target.getMetadata(metadata)) {
            target.removeMetadata(metadata, value.getOwningPlugin());
        }
        sender.sendMessage(CC.prefix("Tu as supprimé la metadata §a" + metadata + "§f de §6" + target.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "dispatchcommand", weight = RankWeight.RESP, description = "Envoyer une commande à un joueur", priority = 24)
    public void dispatchCommand(CommandSender sender, @Param(name = "player") Player target, @Param(name = "command", wildcard = true) String command) {
        Bukkit.dispatchCommand(target, command);
        sender.sendMessage(CC.prefix("Tu as envoyé la commande §6" + command + "§f à §a" + target.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "hide", weight = RankWeight.RESP, description = "Cacher un joueur à un autre", priority = 25)
    public void hide(CommandSender sender, @Param(name = "player") Player player, @Param(name = "target", baseValue = "self") Player target) {
        player.hidePlayer(target);
        sender.sendMessage(CC.prefix("Tu as caché §a" + target.getName() + "§f à §6" + player.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "show", weight = RankWeight.RESP, description = "Montrer un joueur à un autre", priority = 26)
    public void show(CommandSender sender, @Param(name = "player") Player player, @Param(name = "target", baseValue = "self") Player target) {
        player.showPlayer(target);
        sender.sendMessage(CC.prefix("Tu as montré §a" + target.getName() + "§f à §6" + player.getName() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setpickupexperience", weight = RankWeight.RESP, description = "Définir si un joueur peut ramasser de l'expérience", priority = 27)
    public void setpickupExperience(CommandSender sender, @Param(name = "player") Player target, @Param(name = "pickupExperience") boolean pickupExperience) {
        target.setCanPickupExperience(pickupExperience);
        sender.sendMessage(CC.prefix("Tu as mis le joueur §a" + target.getName() + "§f à §6" + target.isCanPickupExperience() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "transfer", weight = RankWeight.RESP, description = "Transférer un joueur sur un autre serveur", priority = 28)
    public void transfer(CommandSender sender, @Param(name = "joueur") Player target, @Param(name = "serveur") String server) {
        ApolloPlayerManager playerManager = Apollo.getPlayerManager();

        Optional<ApolloPlayer> optionalPlayer = playerManager.getPlayer(target.getUniqueId());

        if (optionalPlayer.isEmpty()) {
            sender.sendMessage(CC.prefix("§c§l" + target.getName() + " §cn'est pas sur LunarClient.", CC.AKIRA_PREFIX));
            return;
        }

        TransferModule transferModule = Apollo.getModuleManager().getModule(TransferModule.class);
        transferModule.transfer(optionalPlayer.get(), server)
                .onSuccess(success -> {
                    TransferResponse.Status status = success.getStatus();

                    if (status == TransferResponse.Status.ACCEPTED) {
                        sender.sendMessage(CC.prefix("§b" + target.getName() + " §fa §aaccepté §fle transfère vers le serveur §6" + server + "§f.", CC.AKIRA_PREFIX));
                    } else {
                        sender.sendMessage(CC.prefix("§c§l" + target.getName() + " §ca refusé §fle transfère vers le serveur §c§l" + server + "§c.", CC.AKIRA_PREFIX));
                    }
                });
    }
}
