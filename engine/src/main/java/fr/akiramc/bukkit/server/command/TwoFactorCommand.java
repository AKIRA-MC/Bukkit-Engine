package fr.akiramc.bukkit.server.command;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.annotations.MainCommand;
import fr.akiramc.bukkit.command.annotations.Param;
import fr.akiramc.bukkit.command.annotations.SubCommand;
import fr.akiramc.bukkit.util.SitUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.bukkit.util.totp.AuthUtils;
import fr.akiramc.bukkit.util.totp.QrCodeMap;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.twofactor.TwoFactorHandler;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.bukkit.impl.lobby.LobbyServerData;
import fr.akiramc.shared.util.totp.GoogleAuthenticatorKey;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.map.MapView;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.concurrent.CompletableFuture;

@RequiredArgsConstructor
@MainCommand(names = "2fa", displayName = "Authentification", helpCommand = "help", disableTabCompletion = true)
public class TwoFactorCommand {
    private final BukkitEngine bukkitEngine;

    @SubCommand(names = "setup", weight = RankWeight.VIP, description = "Enregistrer votre 2fa", priority = 1)
    public void setup(Player player) {
        TwoFactorHandler authenticator = bukkitEngine.getClientAPI().getTwoFactorHandler();

        if (!authenticator.canSetup(player.getUniqueId())) {
            player.sendMessage(CC.prefix("§fTa §62FA§f est déjà enregistrée...", CC.AKIRA_PREFIX));
            return;
        }

        ServerData currentServer = bukkitEngine.getClientAPI().getServerHandler().getServer(Bukkit.getIp(), Bukkit.getPort());
        if (!(currentServer instanceof LobbyServerData)) {
            player.sendMessage(CC.prefix("§cTu dois être sur un Lobby pour éxécuter cette commande.", CC.AKIRA_PREFIX));
            return;
        }

        GoogleAuthenticatorKey key = authenticator.setup(player.getUniqueId());
        Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());

        this.getImageFromKey(player, key).whenComplete((image, throwable) -> {
            if (image == null) {
                player.sendMessage(CC.prefix("§cUne erreur est survenue lors de la génération du QR Code.", CC.AKIRA_PREFIX));
                return;
            }

            ItemBuilder item = new ItemBuilder(Material.MAP);
            item.setName("§6§lQR Code");

            MapView view = Bukkit.createMap(player.getWorld());
            view.getRenderers().clear();
            view.addRenderer(new QrCodeMap(image));

            item.setDurability(view.getId());

            player.getInventory().setItem(3, item.toItemStack());
            player.getInventory().setHeldItemSlot(AuthUtils.getQrCodeSlot(player));

            profile.getTwoFactor().setEnabled(true);
            profile.getTwoFactor().setSecretKey(key.getKey());
            bukkitEngine.getClientAPI().getProfileHandler().saveProfile(profile);
        });
    }

    private CompletableFuture<BufferedImage> getImageFromKey(Player player, GoogleAuthenticatorKey key) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return ImageIO.read(new URL(AuthUtils.getQrImageURL(player, key.getKey(), "AKIRA-MC")));
            } catch (IOException e) {
                e.printStackTrace();
            }

            return null;
        }, API.getExecutorService());
    }

    @SubCommand(names = {"auth", "authenticate"}, async = true, description = "Authentifie votre 2fa", priority = 2)
    public void auth(Player player, @Param(name = "code") int code) {
        TwoFactorHandler authenticator = bukkitEngine.getClientAPI().getTwoFactorHandler();

        if (!authenticator.canAuthenticate(player.getUniqueId())) {
            player.sendMessage(CC.prefix("§fTu n'as pas encore §aactivé§f ta §62FA§f...", CC.AKIRA_PREFIX));
            return;
        }

        boolean success = authenticator.tryAuthentication(player.getAddress().getAddress().getHostAddress(), player.getUniqueId(), code);
        if (success) {
            SitUtil.sit(player, false);
            player.sendMessage(CC.prefix("§fCode §acorrect§f, tu as bien été §bauthentifié§f.", CC.AKIRA_PREFIX));
            AuthUtils.removeQrMapFromInventory(player);
        } else {
            player.sendMessage(CC.prefix("§cCode incorrect. Impossible de t'authentifier...", CC.AKIRA_PREFIX));
        }
    }

    @SubCommand(names = "forcereset", weight = RankWeight.ADMIN, async = true)
    public void forceReset(Player player, @Param(name = "player", completePlayers = true) String target) {
        Profile profile = bukkitEngine.getClientAPI().getProfileHandler().loadProfile(target);

        if (profile == null) {
            player.sendMessage(CC.prefix("§cLe joueur §4" + target + "§c n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        if (!profile.getTwoFactor().isEnabled()) {
            player.sendMessage(CC.prefix("§cCe joueur n'a pas activé sa 2FA.", CC.AKIRA_PREFIX));
            return;
        }

        profile.getTwoFactor().setAllowedIp("");
        profile.getTwoFactor().setSecretKey("");
        profile.getTwoFactor().setEnabled(false);
        bukkitEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        player.sendMessage(CC.prefix("La §62FA§f de §b" + profile.getName() + " a bien été §creset§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "reset", async = true, description = "Reset votre 2fa", priority = 3)
    public void reset(Player player) {
        Profile profile = bukkitEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());

        if (!profile.getTwoFactor().isEnabled()) {
            player.sendMessage(CC.prefix("§cTu n'as pas activé de 2FA.", CC.AKIRA_PREFIX));
            return;
        }

        profile.getTwoFactor().setAllowedIp("");
        profile.getTwoFactor().setSecretKey("");
        profile.getTwoFactor().setEnabled(false);
        bukkitEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        player.kickPlayer(CC.prefix("§fTa §62FA§f a bien été §créset§f avec succès.", CC.AKIRA_PREFIX));
    }
}
