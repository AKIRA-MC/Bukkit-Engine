package fr.akiramc.bukkit.player.menu.match.menu.impl.jjk;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.match.menu.impl.uhc.MatchUHCInfoMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchJJK;
import fr.akiramc.shared.match.profile.defaults.MatchJJKProfile;
import fr.akiramc.shared.match.profile.defaults.MatchUHCProfile;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MatchJJKInfoMenu extends MatchUHCInfoMenu<MatchJJK> {
    public MatchJJKInfoMenu(Menu oldMenu, Map<UUID, String> usernames, MatchData<MatchJJK> matchData, MatchUHCProfile matchUHCProfile) {
        super(oldMenu, usernames, matchData, matchUHCProfile);
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = super.getAllButtons(player);

        buttons.put(15, new JJKButton());

        return buttons;
    }

    private class JJKButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM);
            builder.setDurability(SkullType.PLAYER.ordinal());
            builder.setTexture(Heads.GOJO.getBase());
            builder.setName("§6§lJJK");
            builder.hideItemFlags();

            MatchJJKProfile jjkProfile = (MatchJJKProfile) matchData.getMatch().getProfile(player.getUniqueId());

            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.addAll(CC.translateList(player, "matchhistory_jjk_info", String.valueOf(jjkProfile.getExtensionsGiven()),
                    String.valueOf(jjkProfile.getExtensionsReceived()), String.valueOf(jjkProfile.getCorpsesReported()),
                    String.valueOf(jjkProfile.getCursedSpiritsKills())));

            builder.setLore(lore);
            return builder.toItemStack();
        }
    }
}
