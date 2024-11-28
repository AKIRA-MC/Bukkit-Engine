package fr.akiramc.bukkit.player.menu.match.menu.impl.uhc;

import com.google.common.base.Strings;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.player.menu.match.button.uhc.MatchUHCButton;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.match.data.MatchData;
import fr.akiramc.shared.match.data.MatchKillData;
import fr.akiramc.shared.match.defaults.MatchUHC;
import fr.akiramc.shared.match.profile.defaults.MatchRoleProfile;
import fr.akiramc.shared.match.profile.defaults.MatchUHCProfile;
import fr.akiramc.shared.match.win.MatchWinData;
import fr.akiramc.shared.match.win.defaults.MatchRoleWinData;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.text.DecimalFormat;
import java.util.*;

@RequiredArgsConstructor
public class MatchUHCInfoMenu<T extends MatchUHC> extends GlassMenu {
    protected final Menu oldMenu;
    protected final Map<UUID, String> usernames;
    protected final MatchData<T> matchData;
    protected final MatchUHCProfile matchUHCProfile;

    @Override
    public String getTitle(Player player) {
        return "Match " + usernames.get(matchUHCProfile.getUniqueId());
    }

    @Override
    public int getGlassColor() {
        return 4;
    }

    @Override
    public Map<Integer, Button> getAllButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(4, new ProfileButton());

        buttons.put(11, new UHCButton());
        buttons.put(12, new MiningButton());
        buttons.put(13, new WinnersButton());
        buttons.put(14, new KillsButton());

        if (oldMenu != null) {
            buttons.put(22, new BackButton(oldMenu));
        }

        return buttons;
    }

    private class ProfileButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM);
            builder.hideItemFlags();
            builder.setDurability(SkullType.PLAYER.ordinal());

            String name = usernames.get(matchUHCProfile.getUniqueId());
            builder.setSkullOwner(name);
            builder.setName("§6§l" + name);

            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.addAll(CC.translateList(player, "matchhistory_profile_info", TimeUtil.formatDate(matchData.getTime())));

            if (matchUHCProfile instanceof MatchRoleProfile roleProfile) {
                lore.add(CC.translate(player, "matchhistory_menu_profile_information_role", roleProfile.getRoleName()));
            }

            if (matchUHCProfile.isDead()) {
                lore.add(" ");
                UUID killer = matchUHCProfile.getDeathData().getUniqueId();
                String killerName;
                if (!killer.equals(new UUID(0, 0))) {
                    killerName = usernames.get(killer);
                } else {
                    killerName = CC.translate(player, "matchhistory_profile_death_unknown");
                }
                lore.addAll(CC.translateList(player, "matchhistory_profile_death", killerName, TimeUtil.niceTime(matchUHCProfile.getDeathData().getTime())));
            }

            lore.add(" ");
            builder.setLore(lore);
            return builder.toItemStack();
        }
    }

    private class WinnersButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM);
            builder.setDurability(SkullType.PLAYER.ordinal());
            builder.setTexture(Heads.TROPHY.getBase());
            builder.setName(CC.translate(player, "matchhistory_profile_winners"));
            builder.hideItemFlags();

            MatchWinData winData = matchData.getMatch().getWinData();
            List<String> lore;

            if (winData instanceof MatchRoleWinData roleWinData) {
                lore = new ArrayList<>();
                lore.add(" ");
                lore.addAll(CC.translateList(player, "matchhistory_profile_winners_lore", roleWinData.getCampName()));
                lore.add(" ");
            } else {
                lore = new ArrayList<>();
            }

            lore.add(CC.translate(player, "matchhistory_profile_winners_players"));
            for (UUID winner : matchData.getMatch().getWinData().getWinners()) {
                MatchUHCProfile winnerProfile = matchData.getMatch().getProfile(winner);
                MatchRoleProfile roleProfile = winnerProfile instanceof MatchRoleProfile ? (MatchRoleProfile) winnerProfile : null;
                String rolePrefix = roleProfile != null ? roleProfile.getRoleName().substring(0, 2) : "§7";
                lore.add("  §8» " + rolePrefix + usernames.get(winner) + (roleProfile == null ? "" : " §8(" + roleProfile.getRoleName() + "§8)"));
            }

            lore.add(" ");

            builder.setLore(lore);
            return builder.toItemStack();
        }
    }

    private class UHCButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM);
            builder.setDurability(SkullType.PLAYER.ordinal());
            builder.setTexture(Heads.UHC.getBase());
            builder.setName("§6§lUHC");
            builder.hideItemFlags();

            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.addAll(CC.translateList(player, "matchhistory_profile_uhc_lore", String.valueOf(matchUHCProfile.getArrowHit()),
                    String.valueOf(matchUHCProfile.getArrowShot()), getFormat(matchUHCProfile.getDamageDealt()),
                    getFormat(matchUHCProfile.getDamageTaken()), String.valueOf(matchUHCProfile.getGoldenAppleEaten()),
                    String.valueOf(getRate(matchUHCProfile.getArrowHit(), matchUHCProfile.getArrowShot()))));
            lore.add(" ");

            builder.setLore(lore);
            return builder.toItemStack();
        }

        private String getFormat(double value) {
            DecimalFormat format = new DecimalFormat("##.##");
            return format.format(value);
        }

        private int getRate(int value, int maxValue) {
            return MatchUHCButton.getRate(value, maxValue);
        }
    }

    private class MiningButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.DIAMOND_PICKAXE);
            builder.setName(CC.translate(player, "matchhistory_profile_caves"));
            builder.hideItemFlags();

            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.addAll(CC.translateList(player, "matchhistory_profile_caves_lore", String.valueOf(matchUHCProfile.getMinedDiamonds()),
                    String.valueOf(matchUHCProfile.getMinedGold())));
            lore.add(" ");

            builder.setLore(lore);
            return builder.toItemStack();
        }
    }

    private class KillsButton extends Button {
        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.DIAMOND_SWORD);
            builder.setName(CC.translate(player, "matchhistory_profile_kills"));
            builder.hideItemFlags();

            List<String> lore = new ArrayList<>();
            lore.add(" ");
            lore.addAll(CC.translateList(player, "matchhistory_profile_kills_lore", String.valueOf(matchUHCProfile.getKills()),
                    String.valueOf(matchUHCProfile.getAssists())));
            lore.add(" ");

            if (matchUHCProfile.getKillData().isEmpty()) {
                lore.add(CC.translate(player, "matchhistory_profile_kills_players", "§cAucun"));
            } else {
                lore.add(CC.translate(player, "matchhistory_profile_kills_players", ""));
                if (matchUHCProfile instanceof MatchRoleProfile matchRoleProfile && matchRoleProfile.getRoleName().equals("§6Eren")) {
                    lore.add("  §8» §7§kzaufgjazejfgiza");
                } else {
                    for (MatchKillData killData : matchUHCProfile.getKillData()) {
                        UUID killer = killData.getUniqueId();
                        MatchUHCProfile killerProfile = matchData.getMatch().getProfile(killer);

                        MatchRoleProfile roleProfile = killerProfile instanceof MatchRoleProfile ? (MatchRoleProfile) killerProfile : null;
                        String rolePrefix = roleProfile != null ? roleProfile.getRoleName().substring(0, 2) : "§7";

                        String role = roleProfile != null ? " §8(" + roleProfile.getRoleName() + "§8)" : "";
                        lore.add("  §8» " + rolePrefix + usernames.get(killer) + role + " (§e" + TimeUtil.niceTime(killData.getTime()) + "§8)");
                    }
                }
            }

            lore.add(" ");

            builder.setLore(lore);
            return builder.toItemStack();
        }
    }
}
