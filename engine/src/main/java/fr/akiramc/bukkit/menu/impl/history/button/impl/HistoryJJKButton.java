package fr.akiramc.bukkit.menu.impl.history.button.impl;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.impl.history.HistoryFilter;
import fr.akiramc.bukkit.menu.impl.history.button.AbstractHistoryButton;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.history.data.HistoryData;
import fr.akiramc.shared.history.defaults.HistoryJJK;
import fr.akiramc.shared.history.profile.defaults.HistoryJJKProfile;
import fr.akiramc.shared.history.profile.defaults.HistoryUHCProfile;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.util.TimeUtil;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class HistoryJJKButton extends AbstractHistoryButton<HistoryData<HistoryJJK>> {
    public HistoryJJKButton(Menu oldMenu, Profile profile, HistoryData<HistoryJJK> historyData) {
        super(oldMenu, profile, historyData, HistoryFilter.JJK);
    }

    @Override
    public ItemStack getItem(Player player) {
        ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM);
        builder.setDurability(SkullType.PLAYER.ordinal());
        builder.setTexture(Heads.GOJO.getBase());

        HistoryData<HistoryJJK> historyData = getHistoryData();
        HistoryJJK history = historyData.getHistory();
        builder.setName("§6§lMatch " + historyData.getId().toString().substring(0, 6));

        HistoryJJKProfile profile = history.getProfile(this.profile.getUniqueId());
        List<String> lore = new ArrayList<>(List.of(
                " ",
                "§8┃ §7Informations:",
                " §8» §7Host: §b" + API.getProfileHandler().getUsername(history.getHostUniqueId()),
                " §8» §7Name: §b" + history.getGameName(),
                " §8» §7Durée: §b" + TimeUtil.niceTime(history.getDuration()),
                " §8» §7Date: §b" + TimeUtil.formatDate(historyData.getTime()),
                " ",
                "§8┃ §7" + this.profile.getName() + ":",
                " §8» §7Kills: §c" + profile.getKills(),
                " §8» §7Mort: §c" + (profile.isDead() ? "§aOui" : "§cNon"),
                " §8» §7Rôle: §c" + profile.getRoleName(),
                " §8» §7Dégâts: §c" + getFormat(profile.getDamageDealt()) + "§4❤ §8┃ §c" + getFormat(profile.getDamageTaken()) + "§4❤"

        ));
        List<HistoryJJKProfile> profiles = new ArrayList<>(history.getProfiles());
        profiles.removeIf(HistoryUHCProfile::isDead);
        if (!profiles.isEmpty()) {
            lore.add(" ");
            lore.add("§8┃ §aGagnants: §8(" + history.getWinData().getCampName() + "§8)");

            int i = 5;
            for (HistoryJJKProfile profile1 : profiles) {
                if (i == 0) {
                    lore.add(" §8» §7§oet " + (profiles.size() - 5) + " autres...");
                    break;
                }
                String name = API.getProfileHandler().getUsername(profile1.getUniqueId());
                lore.add(" §8» §7" + name + " §8[§c" + profile1.getKills() + "§8]");
                i--;
            }
        }
        lore.add(" ");
        lore.add(CC.CLICK_ME);

        builder.setLore(lore);
        return builder.toItemStack();
    }

    private String getFormat(double value) {
        DecimalFormat format = new DecimalFormat("##.#");
        return format.format(value);
    }

}
