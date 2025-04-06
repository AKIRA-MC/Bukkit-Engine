package fr.akiramc.bukkit.player.menu.match.button.uhc;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.player.menu.match.MatchFilter;
import fr.akiramc.bukkit.player.menu.match.MatchMenu;
import fr.akiramc.bukkit.player.menu.match.button.AbstractMatchButton;
import fr.akiramc.bukkit.util.ModeUtil;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.defaults.MatchUHC;
import fr.akiramc.shared.match.profile.MatchProfile;
import fr.akiramc.shared.match.profile.defaults.MatchRoleProfile;
import fr.akiramc.shared.match.profile.defaults.MatchUHCProfile;
import fr.akiramc.shared.match.win.MatchWinData;
import fr.akiramc.shared.mode.Mode;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.util.TimeUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class MatchUHCButton<T extends MatchUHC> extends AbstractMatchButton<T> {
    public MatchUHCButton(Menu oldMenu, Menu menu, Profile profile, MatchData<T> matchData, MatchFilter filter) {
        super(oldMenu, menu, profile, matchData, filter);
    }

    @Override
    public ItemStack getItem(Player player) {
        Mode mode = API.getModeHandler().getMode(matchData.getModeId());

        ItemBuilder builder = new ItemBuilder(ModeUtil.getDisplayItem(player, mode));
        builder.setName("§6§lMatch " + matchData.getId().toString().substring(0, 6));
        MatchUHC match = matchData.getMatch();

        MatchUHCProfile profile = match.getProfile(this.profile.getUniqueId());
        List<String> lore = new ArrayList<>();

        lore.add(" ");
        lore.addAll(CC.translateList(player, "matchhistory_menu_game_information", API.getProfileHandler().getUsername(match.getHostUniqueId()),
                match.getGameName(), TimeUtil.niceTime(match.getDuration()), TimeUtil.formatDate(matchData.getTime())));

        if (profile != null) {
            lore.add(" ");
            lore.addAll(CC.translateList(player, "matchhistory_menu_profile_information", this.profile.getName(), String.valueOf(profile.getKills()),
                    (profile.isDead() ? "§a" + CC.translate(player, "yes") : "§c" + CC.translate(player, "no"))));

            if (profile instanceof MatchRoleProfile roleProfile) {
                lore.add(CC.translate(player, "matchhistory_menu_profile_information_role", roleProfile.getRoleName()));
            }
            lore.add(CC.translate(player, "matchhistory_menu_profile_information_damages",
                    getFormat(profile.getDamageDealt()), getFormat(profile.getDamageTaken())));
        }

        MatchWinData winData = match.getWinData();
        Collection<UUID> winners = winData.getWinners();
        if (!winners.isEmpty()) {
            lore.add(" ");
            lore.add(CC.translate(player, "matchhistory_menu_winner_title",
                    (winData.hasTeam() ? " §7(" + winData.getTeamName() + "§7)" : "")));
            int i = 5;
            for (UUID winner : winners) {
                if (i == 0) {
                    lore.add(CC.translate(player, "matchhistory_other", String.valueOf(winners.size() - 5)));
                    break;
                }
                MatchUHCProfile uhcProfile = match.getProfile(winner);
                String name = API.getProfileHandler().getUsername(uhcProfile.getUniqueId());
                lore.add(CC.translate(player, "matchhistory_menu_other", name, String.valueOf(uhcProfile.getKills())));
                i--;
            }
        }
        lore.add(" ");

        Profile apiProfile = API.getProfileHandler().getProfile(player.getUniqueId());
        boolean hasPermission = apiProfile.getRanks().hasPermission(RankWeight.ADMIN);

        if (hasPermission) {
            lore.add(CC.translate(player, "matchhistory_menu_delete"));
        }

        lore.add(CC.CLICK_ME);
        builder.setLore(lore);
        return builder.toItemStack();
    }

    @Override
    public boolean onPreClicked(Player player, ClickType clickType) {
        Profile apiProfile = API.getProfileHandler().getProfile(player.getUniqueId());
        boolean hasPermission = apiProfile.getRanks().hasPermission(RankWeight.ADMIN);

        if (!hasPermission || clickType != ClickType.DROP) {
            return false;
        }

        BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu(CC.translate(player, "matchhistory_menu_delete_title",
                matchData.getId().toString().substring(0, 8)), getItem(player), oldMenu, (p) -> API.getExecutorService().execute(() -> {
            MatchUHC<MatchUHCProfile, MatchWinData> match = matchData.getMatch();

            for (MatchProfile matchProfile : match.getProfiles()) {
                Profile apiMatchProfile = API.getProfileHandler().loadProfile(matchProfile.getUniqueId());
                if (apiMatchProfile == null) {
                    continue;
                }

                apiMatchProfile.getMatch().removeMatchId(matchData.getId());
                API.getProfileHandler().saveProfile(apiMatchProfile);
            }

            API.getMatchHandler().deleteMatch(matchData.getId());
            BukkitAPI.getMenuHandler().openMenu(p, new MatchMenu(oldMenu, apiProfile));
        })));


        return true;
    }

    public static String getFormat(double value) {
        DecimalFormat format = new DecimalFormat("##.#");
        return format.format(value);
    }

    public static int getRate(int value, int maxValue) {
        if (maxValue == 0) {
            return 0;
        }

        return (int) Math.round((double) value / maxValue * 100.0D);
    }
}
