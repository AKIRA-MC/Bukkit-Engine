package fr.akiramc.bukkit.twofactor;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.command.impl.TwoFactorCommand;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.bukkit.util.nms.SitUtil;
import fr.akiramc.bukkit.util.totp.*;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.twofactor.TwoFactorHandler;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.map.MapView;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.UUID;

public class EngineTwoFactorHandler implements TwoFactorHandler {

    private final GoogleAuthenticator authenticator = new GoogleAuthenticator();
    private final ClientAPI api;

    public EngineTwoFactorHandler(BukkitEngine plugin) {
        this.api = plugin.getClientAPI();
    }

    @Override
    public void setup(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) return;

        Profile profile = api.getProfileHandler().getProfile(uuid);

        GoogleAuthenticatorKey key = authenticator.createCredentials();

        try {
            URL url = new URL(AuthUtils.getQrImageURL(player, key.getKey(), "AkiraMC"));
            BufferedImage image = ImageIO.read(url);

            ItemBuilder item = new ItemBuilder(Material.MAP);
            item.setName("§aQR Code");
            item.addLoreLine("§72fa QR Code");

            MapView view = Bukkit.createMap(player.getWorld());
            view.getRenderers().clear();
            view.addRenderer(new QrCodeMap(image));

            item.setDurability(view.getId());

            player.getInventory().setItem(3, item.toItemStack());
            player.getInventory().setHeldItemSlot(AuthUtils.getQrCodeSlot(player));

            profile.getTwoFactor().setEnabled(true);
            profile.getTwoFactor().setSecretKey(key.getKey());
            api.getProfileHandler().saveProfileForceMongo(profile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean authenticate(UUID uuid, int code) {
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) return false;

        if (code < 0) {
            player.sendMessage(CC.error("Code invalide !"));
            return false;
        }

        Profile profile = api.getProfileHandler().getProfile(uuid);

        if (!AuthUtils.checkCode(profile.getTwoFactor().getSecretKey(), code)) {
            player.sendMessage(CC.error("Code invalide !"));
            return false;
        }

        AuthUtils.removeQrMapFromInventory(player);

        profile.getTwoFactor().setAllowedIp(profile.getCurrentIp());
        api.getProfileHandler().saveProfileForceMongo(profile);

        SitUtil.sit(player, false);

        player.sendMessage(CC.prefix("Vous êtes maintenant §aconnecté§f."));
        return true;
    }

    @Override
    public boolean canSetup(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) return false;

        Profile profile = api.getProfileHandler().getProfile(player.getUniqueId());

        if (profile.getTwoFactor().isEnabled()) {
            player.sendMessage(CC.error("L'authentification à deux facteurs est déjà activée !"));
            return false;
        }

        if (!profile.getTwoFactor().getSecretKey().isEmpty()) {
            player.sendMessage(CC.error("L'authentification à deux facteurs est déjà activée !"));
            return false;
        }

        return true;
    }

    @Override
    public boolean canAuthenticate(UUID uuid) {
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) return false;

        Profile profile = api.getProfileHandler().getProfile(player.getUniqueId());

        if (!profile.getTwoFactor().isEnabled()) {
            player.sendMessage(CC.error("L'authentification à deux facteurs n'est pas activée !"));
            return false;
        }

        if (profile.getTwoFactor().getSecretKey().equalsIgnoreCase("")) {
            player.sendMessage(CC.error("L'authentification à deux facteurs n'est pas activée !"));
            return false;
        }

        return true;
    }
}
