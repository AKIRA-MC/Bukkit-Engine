package fr.akiramc.bukkit.player.menu.match.button.uhc;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.defaults.ConfirmationMenu;
import fr.akiramc.bukkit.player.menu.match.MatchFilter;
import fr.akiramc.bukkit.player.menu.match.MatchMenu;
import fr.akiramc.bukkit.player.menu.match.button.AbstractMatchButton;
import fr.akiramc.bukkit.player.menu.match.button.AbstractMatchButton;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.data.MatchDeathData;
import fr.akiramc.shared.match.defaults.MatchUHC;
import fr.akiramc.shared.match.defaults.MatchUHC;
import fr.akiramc.shared.match.profile.MatchProfile;
import fr.akiramc.shared.match.profile.defaults.MatchRoleProfile;
import fr.akiramc.shared.match.profile.defaults.MatchUHCProfile;
import fr.akiramc.shared.match.win.MatchWinData;
import fr.akiramc.shared.match.win.defaults.MatchRoleWinData;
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
        ItemBuilder builder = new ItemBuilder(matchFilter.getGameMode().getItem(player));
        builder.setName("§6§lMatch " + matchData.getId().toString().substring(0, 6));
        MatchUHC match = matchData.getMatch();

        MatchUHCProfile profile = match.getProfile(this.profile.getUniqueId());
        List<String> lore = new ArrayList<>();

        lore.add(" ");
        lore.add("§8┃ Informations:");
        lore.add(" §8» §7Host: §b" + API.getProfileHandler().getUsername(match.getHostUniqueId()));
        lore.add(" §8» §7Name: §b" + match.getGameName());
        lore.add(" §8» §7Durée: §b" + TimeUtil.niceTime(match.getDuration()));
        lore.add(" §8» §7Date: §b" + TimeUtil.formatDate(matchData.getTime()));

        if (profile != null) {
            lore.add(" ");
            lore.add("§8┃ " + this.profile.getName() + ":");
            lore.add(" §8» §7Kills: §c" + profile.getKills());
            lore.add(" §8» §7Mort: §c" + (profile.isDead() ? "§aOui" : "§cNon"));

            if (profile instanceof MatchRoleProfile roleProfile) {
                lore.add(" §8» §7Rôle: §c" + roleProfile.getRoleName());
            }
            lore.add(" §8» §7Dégâts: §c" + getFormat(profile.getDamageDealt()) + "§4❤ §8┃ §c" + getFormat(profile.getDamageTaken()) + "§4❤");
        }

        MatchWinData winData = match.getWinData();
        Collection<UUID> winners = winData.getWinners();
        if (!winners.isEmpty()) {
            lore.add(" ");
            lore.add("§8┃ §aGagnants" + (winData instanceof MatchRoleWinData roleWinData ? " §8(" + roleWinData.getCampName() + "§8)" : "") + "§a:");
            int i = 5;
            for (UUID winner : winners) {
                if (i == 0) {
                    lore.add(" §8» §7§oet " + (winners.size() - 5) + " autres...");
                    break;
                }
                MatchUHCProfile uhcProfile = match.getProfile(winner);
                String name = API.getProfileHandler().getUsername(uhcProfile.getUniqueId());
                lore.add(" §8» §7" + name + " §8[§c" + uhcProfile.getKills() + "§8]");
                i--;
            }
        }
        lore.add(" ");

        Profile apiProfile = API.getProfileHandler().getProfile(player.getUniqueId());
        boolean hasPermission = apiProfile.getRanks().hasPermission(RankWeight.ADMIN);

        if (hasPermission) {
            lore.add("§6§l» §eTouche-drop: §cSupprimer");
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

        BukkitAPI.getMenuHandler().openMenu(player, new ConfirmationMenu("§cSuppression du match " + matchData.getId().toString().substring(0, 8), getItem(player), oldMenu, (p) -> {
            API.getExecutorService().execute(() -> {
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
            });
        }));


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
