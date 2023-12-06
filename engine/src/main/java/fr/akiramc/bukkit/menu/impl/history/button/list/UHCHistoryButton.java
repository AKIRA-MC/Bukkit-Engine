package fr.akiramc.bukkit.menu.impl.history.button.list;

import fr.akiramc.bukkit.menu.impl.history.button.AbstractHistoryButton;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.history.data.ClientHistoryData;
import fr.akiramc.shared.history.impl.ClientUHCHistory;
import fr.akiramc.shared.profile.ClientProfile;
import fr.akiramc.shared.util.TimeUtil;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.List;

public class UHCHistoryButton extends AbstractHistoryButton<ClientHistoryData<ClientUHCHistory>> {

    public UHCHistoryButton(ClientProfile profile, ClientHistoryData<ClientUHCHistory> historyData) {
        super(profile, historyData);
    }

    @Override
    public ItemStack getItem(Player player) {
        ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM);
        builder.setDurability(SkullType.PLAYER.ordinal());
        builder.setTexture(Heads.GOLDEN_APPLE.getBase());

        ClientHistoryData<ClientUHCHistory> historyData = getHistoryData();
        builder.setName("§6§l" + historyData.getId().toString().substring(0, 8));

        List<String> lore = List.of(
                " ",
                "§8┃ §7Informations :",
                " §8» §7Date : " + TimeUtil.formatDate(historyData.getTime())
        );

        builder.setLore(lore);
        return builder.toItemStack();
    }


}
