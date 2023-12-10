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
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.util.TimeUtil;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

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
        builder.setName("§6§l" + historyData.getId().toString().substring(0, 8));

        List<String> lore = List.of(
                " ",
                "§8┃ §7Informations :",
                " §8» §7Host : §a" + API.getProfileHandler().getUsername(history.getHostUniqueId()),
                " §8» §7Name : §a" + history.getGameName(),
                " §8» §7Durée : §a" + TimeUtil.niceTime(history.getDuration()),
                " §8» §7Date : §a" + TimeUtil.formatDate(historyData.getTime()),
                " ",
                CC.CLICK_ME
        );

        builder.setLore(lore);
        return builder.toItemStack();
    }
}
