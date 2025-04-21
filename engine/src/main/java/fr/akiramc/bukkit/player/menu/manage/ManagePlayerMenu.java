package fr.akiramc.bukkit.player.menu.manage;

import com.google.gson.JsonObject;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.menu.pagination.small.SmallPaginatedMenu;
import fr.akiramc.bukkit.player.menu.ProfileMenu;
import fr.akiramc.bukkit.player.menu.alts.AltsListMenu;
import fr.akiramc.bukkit.player.menu.punishments.PunishmentCategoryListMenu;
import fr.akiramc.bukkit.player.menu.punishments.PunishmentListMenu;
import fr.akiramc.bukkit.punishments.PunishmentCategory;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.mongo.MongoCollection;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.PunishmentHandler;
import fr.akiramc.shared.rank.RankWeight;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public class ManagePlayerMenu extends SmallPaginatedMenu {
    private final BukkitEngine bukkitEngine;
    private final Profile profile;
    private final Guild guild;

    private final Menu oldMenu;

    private String discordName = "";

    @Override
    @SneakyThrows
    public void onOpen(Player player) {
        if (this.alreadyRequested) {
            return;
        }
        alreadyRequested = true;

        if (profile.getDiscordId() == null) {
            discordName = null;
            this.manualUpdate(player);
            return;
        }
        URL url = new URL("https://discord.com/api/v9/users/" + profile.getDiscordId());
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setRequestProperty("Authorization", "Bot " + bukkitEngine.getBotToken());

        BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null) {
            response.append(line);
        }
        in.close();

        JsonObject object = MongoCollection.GSON.fromJson(response.toString(), JsonObject.class);

        discordName = object.get("username").getAsString();
        this.manualUpdate(player);
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Manage " + profile.getName();
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(0, new ProfileMenu.ProfileButton(bukkitEngine, profile, this, guild));
        buttons.put(1, new DiscordLinkButton());
        buttons.put(2, new CheckPunishmentsButton());
        buttons.put(3, new PunishPlayerButton());
        buttons.put(4, new ManageAltsButton());

        return buttons;
    }

    @Override
    public Menu getOldMenu() {
        return oldMenu;
    }

    private class DiscordLinkButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            String status = discordName == null ? CC.translate(player, "manage_menu_link_1") :
                    discordName.isEmpty() ? CC.translate(player, "manage_menu_link_2") : "§6" + discordName;
            return new ItemBuilder(Material.NAME_TAG).setName(CC.translate(player, "manage_menu_link"))
                    .setLore(CC.translateList(player, "manage_menu_link_lore", status)).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            Profile viewingProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!viewingProfile.getRanks().hasPermission(RankWeight.RESP)) {
                player.sendMessage(CC.translate(player, "no_permission"));
                return;
            }

            if (clickType == ClickType.DROP) {
                BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu(CC.translate(player, "manage_menu_unlink_account"), this.getItem(player),
                        ManagePlayerMenu.this, target -> {
                    profile.setDiscordId(null);
                    API.getProfileHandler().saveProfile(profile);
                    discordName = null;
                }));
            }
        }
    }

    private class CheckPunishmentsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.COMPASS).setName(CC.translate(player, "manage_menu_punishments"))
                    .setLore(CC.translateList(player, "manage_menu_punishments_lore")).addLoreLine(" ")
                    .addLoreLine(CC.translate(player, "click_me")).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            PunishmentListMenu menu = new PunishmentListMenu(ManagePlayerMenu.this, profile.getName(), profile.getUniqueId(), false);
            BukkitAPI.getMenuHandler().openMenu(player, menu);
        }
    }

    private class PunishPlayerButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(1).setName(CC.translate(player, "manage_menu_punish"))
                    .setLore(CC.translateList(player, "manage_menu_punish_lore"))
                    .addLoreLine(" ").addLoreLine(CC.translate(player, "click_me")).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new PunishmentCategoryListMenu(bukkitEngine, ManagePlayerMenu.this,
                    profile, PunishmentCategory.GAME));
        }
    }

    private class ManageAltsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.WATCH).setName(CC.translate(player, "manage_menu_alts"))
                    .setLore(CC.translateList(player, "manage_menu_alts_lore"))
                    .addLoreLine(" ").addLoreLine(CC.translate(player, "click_me")).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new AltsListMenu(ManagePlayerMenu.this, profile));
        }
    }
}
