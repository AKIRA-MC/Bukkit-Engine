package fr.akiramc.bukkit.menu.impl.history.button.list;

import fr.akiramc.bukkit.menu.impl.history.button.AbstractHistoryButton;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.history.defaults.UHCHistory;
import fr.akiramc.shared.history.list.ClientUHCHistory;
import fr.akiramc.shared.profile.ClientProfile;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.util.TimeUtil;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UHCHistoryButton extends AbstractHistoryButton<UHCHistory> {

    public UHCHistoryButton(ClientProfile profile, ClientUHCHistory history) {
        super(profile, history);
    }

    @Override
    public ItemStack getItem(Player player) {
        Profile profile = getProfile();
        UHCHistory history = getHistory();

        ItemBuilder builder = new ItemBuilder(Material.PAPER);
        builder.setName("§6§l" + history.getId().toString().substring(0, 8));

        List<String> lore = new ArrayList<>(
                List.of(
                        " ",
                        "§8┃ §7Informations :",
                        " §8» §7Name : §a" + history.getGameName(),
                        " §8» §7Host : §a" + API.getProfileHandler().getUsername(history.getHostId()),
                        " §8» §7Durée : §a" + TimeUtil.niceTime(history.getDuration()),
                        " ",
                        "§8┃ §7Temps :",
                        " §8» §7Lancée : §a" + TimeUtil.formatDate(history.getStartedTime()),
                        " §8» §7Terminée : §a" + TimeUtil.formatDate(history.getEndedTime()),
                        "",
                        "§8┃ §7Victoires :"
                )
        );

        for (UUID winner : history.getWinners()) {
            lore.add(" §8» §7" + API.getProfileHandler().getUsername(winner));
        }

        lore.add(" ");
        lore.add(CC.CLICK_ME);

        builder.setLore(lore);
        return builder.toItemStack();
    }
}
