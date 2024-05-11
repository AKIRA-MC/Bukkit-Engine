package fr.akiramc.bukkit.player.menu.settings;

import fr.akiramc.bukkit.BukkitEngine;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.player.menu.MenuI18n;
import fr.akiramc.bukkit.player.menu.ProfileMenu;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.i18n.TranslatableLang;
import fr.akiramc.shared.profile.Profile;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public class LanguageMenu extends GlassMenu {
    private final BukkitEngine bukkitEngine;

    private final Profile targetProfile;
    private final Guild guild;

    private final Menu oldMenu;
    private final MenuI18n locale;

    public LanguageMenu(BukkitEngine bukkitEngine, Profile targetProfile, Guild guild, Menu oldMenu) {
        this.bukkitEngine = bukkitEngine;
        this.targetProfile = targetProfile;
        this.guild = guild;
        this.oldMenu = oldMenu;
        this.locale = API.translation(MenuI18n.class, targetProfile);
    }

    @Override
    public String getTitle(Player player) {
        return locale.getLanguageMenuTitle();
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        return Map.of(
                12, new Button() {
                    @Override
                    public ItemStack getItem(Player player) {
                        return new ItemBuilder(Heads.FRANCE.createItemStack(player))
                                .setName("§6§lFrançais")
                                .setLore("§7Cliquez pour passer en §bfrançais")
                                .toItemStack();
                    }

                    @Override
                    public void clicked(Player player, ClickType clickType) {
                        targetProfile.setLang(TranslatableLang.FR);
                        API.getProfileHandler().saveProfile(targetProfile);
                        bukkitEngine.getMenuHandler().openMenu(new ProfileMenu(bukkitEngine, targetProfile, guild, oldMenu), player);
                    }
                },
                14, new Button() {
                    @Override
                    public ItemStack getItem(Player player) {
                        return new ItemBuilder(Heads.USA.createItemStack(player))
                                .setName("§6§lEnglish")
                                .setLore("§7Click to switch to §benglish")
                                .toItemStack();
                    }

                    @Override
                    public void clicked(Player player, ClickType clickType) {
                        targetProfile.setLang(TranslatableLang.EN);
                        API.getProfileHandler().saveProfile(targetProfile);
                        bukkitEngine.getMenuHandler().openMenu(new ProfileMenu(bukkitEngine, targetProfile, guild, oldMenu), player);
                    }
                }
        );
    }

    @Override
    public int getSize() {
        return 27;
    }
}
