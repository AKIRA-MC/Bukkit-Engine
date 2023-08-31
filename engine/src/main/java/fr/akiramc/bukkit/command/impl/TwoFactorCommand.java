package fr.akiramc.bukkit.command.impl;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.twofactor.TwoFactorHandler;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

@RequiredArgsConstructor
@MainCommand(displayName = "2fa", names = "2fa", helpCommand = "help")
public class TwoFactorCommand {

    private final BukkitEngine plugin;

    @SubCommand(names = "setup")
    public void setup(Player player) {
        TwoFactorHandler authenticator = plugin.getTwoFactorHandler();

        if (!authenticator.canSetup(player.getUniqueId())) {
            return;
        }

        authenticator.setup(player.getUniqueId());
    }

    @SubCommand(names = {"auth", "authenticate"})
    public void auth(Player player, @Param(name = "code") int code) {
        TwoFactorHandler authenticator = plugin.getTwoFactorHandler();

        if (!authenticator.canAuthenticate(player.getUniqueId())) {
            return;
        }

        authenticator.authenticate(player.getUniqueId(), code);
    }

    @SubCommand(names = "forcereset" , weight = RankWeight.ADMIN, async = true)
    public void forceReset(Player player, @Param(name = "player") String target) {
        Profile profile = plugin.getClientAPI().getProfileHandler().loadProfile(target);

        if (profile == null) {
            player.sendMessage(CC.error("Le joueur n'existe pas !"));
            return;
        }

        if (!profile.getTwoFactor().isEnabled()) {
            player.sendMessage(CC.error("Ce joueur n'a pas activé la 2fa !"));
            return;
        }

        profile.getTwoFactor().setAllowedIp("");
        profile.getTwoFactor().setSecretKey("");
        profile.getTwoFactor().setEnabled(false);
        plugin.getClientAPI().getProfileHandler().saveProfileForceMongo(profile);

        player.sendMessage(CC.prefix("Vous avez reset le 2fa de " + profile.getName() + "!"));
    }

    @SubCommand(names = "reset" , async = true)
    public void reset(Player player) {
        Profile profile = plugin.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());

        if (!profile.getTwoFactor().isEnabled()) {
            player.sendMessage(CC.error("Vous n'avez pas activé la 2fa !"));
            return;
        }

        profile.getTwoFactor().setAllowedIp("");
        profile.getTwoFactor().setSecretKey("");
        profile.getTwoFactor().setEnabled(false);
        plugin.getClientAPI().getProfileHandler().saveProfileForceMongo(profile);

        player.sendMessage(CC.prefix("Vous avez reset votre 2fa !"));
    }


}
