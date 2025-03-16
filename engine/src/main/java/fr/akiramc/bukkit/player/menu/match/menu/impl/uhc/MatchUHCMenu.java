package fr.akiramc.bukkit.player.menu.match.menu.impl.uhc;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.player.menu.match.MatchFilter;
import fr.akiramc.bukkit.player.menu.match.button.uhc.MatchUHCButton;
import fr.akiramc.bukkit.player.menu.match.menu.AbstractMatchMenu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.data.MatchDeathData;
import fr.akiramc.shared.match.data.MatchKillData;
import fr.akiramc.shared.match.defaults.MatchUHC;
import fr.akiramc.shared.match.profile.MatchProfile;
import fr.akiramc.shared.match.profile.defaults.MatchRoleProfile;
import fr.akiramc.shared.match.profile.defaults.MatchUHCProfile;
import fr.akiramc.shared.mode.Mode;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.stream.Collectors;

public abstract class MatchUHCMenu<T extends MatchUHC, P extends MatchUHCProfile> extends AbstractMatchMenu<T> {
    protected final Map<UUID, String> usernames = new HashMap<>();

    public MatchUHCMenu(Menu oldMenu, Profile profile, MatchData<T> matchData, MatchFilter matchFilter) {
        super(oldMenu, profile, matchData, matchFilter);
    }

    @Override
    public void onOpen(Player player) {
        if (this.alreadyRequested) {
            return;
        }

        alreadyRequested = true;

        Collection<MatchUHCProfile> profiles = matchData.getMatch().getProfiles();
        Set<UUID> uuids = profiles.stream().map(MatchProfile::getUniqueId).collect(Collectors.toSet());
        Map<UUID, String> usernames = API.getProfileHandler().getUsernames(uuids);

        this.usernames.putAll(usernames);
        Bukkit.getScheduler().runTask(BukkitAPI.getPlugin(), () -> this.manualUpdate(player));
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Match - " + getMatchData().getId().toString().substring(0, 6);
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        List<P> profiles = new ArrayList<P>(matchData.getMatch().getProfiles());
        profiles.sort((uhcProfile1, uhcProfile2) -> {
            String username1 = usernames.get(uhcProfile1.getUniqueId());
            String username2 = usernames.get(uhcProfile2.getUniqueId());

            if (username1 == null || username2 == null) {
                return 0;
            }

            return username1.compareTo(username2);
        });
        for (P uhcProfile : profiles) {
            buttons.put(buttons.size(), new GameProfileButton(uhcProfile, usernames.get(uhcProfile.getUniqueId())));
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        return Map.of(4, new MatchUHCButton<>(this, this, profile, matchData, matchFilter));
    }

    @RequiredArgsConstructor
    private class GameProfileButton extends Button {
        private final P uhcProfile;
        private final String username;

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM);
            builder.setDurability(SkullType.PLAYER.ordinal());
            builder.setSkullOwner(username);
            builder.setName("§6§l" + (username == null ? "§c" + CC.translate(player, "loading") + "..." : username));

            Mode mode = API.getModeHandler().getMode(matchData.getModeId());
            T match = matchData.getMatch();

            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.add(CC.translate(player, "matchhistory_preview_information"));

            if (uhcProfile instanceof MatchRoleProfile roleProfile) {
                lore.add(CC.translate(player, "matchhistory_menu_profile_information_role", roleProfile.getRoleName()));
            }

            Profile apiProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            Collection<MatchKillData> kills = uhcProfile.getKillData();
            boolean hideKills = (kills.isEmpty() || hideKills(player, uhcProfile)) && !apiProfile.getRanks().hasPermission(RankWeight.RESP);

            lore.addAll(CC.translateList(player, "matchhistory_preview_lore", String.valueOf(uhcProfile.getGoldenAppleEaten()),
                    MatchUHCButton.getFormat(uhcProfile.getDamageDealt()), MatchUHCButton.getFormat(uhcProfile.getDamageTaken()),
                    String.valueOf(uhcProfile.getArrowShot()), String.valueOf(MatchUHCButton.getRate(uhcProfile.getArrowHit(), uhcProfile.getArrowShot())),
                    String.valueOf(uhcProfile.getMinedDiamonds()), String.valueOf(uhcProfile.getMinedGold()),
                    (hideKills ? "§c0" : "§c" + uhcProfile.getKills()), String.valueOf(uhcProfile.getAssists())));

            if (!hideKills) {
                for (MatchKillData killData : kills) {
                    String username = usernames.get(killData.getUniqueId());
                    if (username == null) {
                        continue;
                    }

                    StringBuilder line = new StringBuilder(" §8» §7" + username + ": ");
                    P killerProfile = (P) match.getProfile(killData.getUniqueId());
                    if (killerProfile instanceof MatchRoleProfile roleProfile) {
                        String roleName = roleProfile.getRoleName();
                        String roleColor = roleName.substring(0, 2);
                        line.append(roleProfile.getRoleName())
                                .append(" §8(").append(roleColor)
                                .append(TimeUtil.niceTime(killData.getTime()))
                                .append("§8)");
                    } else {
                        line.append(TimeUtil.niceTime(killData.getTime()));
                    }

                    lore.add(line.toString());
                }
            } else {
                lore.add(CC.translate(player, "matchhistory_preview_no_victim"));
            }


            if (uhcProfile.isDead()) {
                lore.add(" ");
                lore.add(CC.translate(player, "matchhistory_preview_death_title"));
                MatchDeathData deathData = uhcProfile.getDeathData();

                String killerColor = deathData.getUniqueId().equals(new UUID(0, 0)) ?
                        "§c" : match.getProfile(deathData.getUniqueId()) instanceof MatchRoleProfile roleProfile ? roleProfile.getRoleName().substring(0, 2) : "§c";
                String killerName = !deathData.getUniqueId().equals(new UUID(0, 0)) ?
                        usernames.get(deathData.getUniqueId()) : CC.translate(player, "matchhistory_profile_death_unknown");
                String deathTime = TimeUtil.niceTime(deathData.getTime());
                String line = CC.translate(player, "matchhistory_preview_killer", killerName == null ? "" : killerName);

                MatchUHCProfile killerProfile = match.getProfile(deathData.getUniqueId());
                if (killerProfile instanceof MatchRoleProfile roleProfile) {
                    line += " §8(" + roleProfile.getRoleName() + "§8)";
                }

                lore.add(line);
                lore.add(CC.translate(player, "matchhistory_preview_death_time", killerColor + deathTime));
            }

            Map<String, String> subVariables = getSubValues(uhcProfile);
            if (!subVariables.isEmpty()) {

                lore.add(" ");
                lore.add("§8┃ " + mode.getDisplayName() + ":");
                subVariables.forEach((key, value) -> lore.add(" §8» §7" + key + ": §c" + value));
            }

            lore.add(" ");
            lore.add(CC.CLICK_ME);
            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            BukkitAPI.getMenuHandler().openMenu(player, new MatchUHCInfoMenu<>(MatchUHCMenu.this, usernames, matchData, uhcProfile));
        }
    }

    public Map<String, String> getSubValues(P uhcProfile) {
        return new HashMap<>();
    }

    public boolean hideKills(Player player, P uhcProfile) {
        return false;
    }
}
