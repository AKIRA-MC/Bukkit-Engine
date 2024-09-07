package fr.akiramc.bukkit.player.menu.history.menu.impl.allstars;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.history.data.HistoryData;
import fr.akiramc.shared.history.data.HistoryKillData;
import fr.akiramc.shared.history.defaults.HistoryAllStars;
import fr.akiramc.shared.history.profile.defaults.HistoryAllStarsProfile;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.text.DecimalFormat;
import java.util.*;

@RequiredArgsConstructor
public class HistoryAllStarsInfoMenu extends GlassMenu {
    private final Menu oldMenu;
    private final Map<UUID, String> usernames;
    private final HistoryData<HistoryAllStars> historyData;
    private final HistoryAllStarsProfile historyAllStarsProfile;

    @Override
    public String getTitle(Player player) {
        return "Historique de " + usernames.get(historyAllStarsProfile.getUniqueId());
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

            String name = usernames.get(historyAllStarsProfile.getUniqueId());
            builder.setSkullOwner(name);
            builder.setName("§6§l" + name);

            List<String> lore = new ArrayList<>(List.of(
                    " ",
                    "§8┃ Informations:",
                    " §8» §7Date: §a" + TimeUtil.formatDate(historyData.getTime()),
                    " §8» §7Rôle: §a" + historyAllStarsProfile.getRoleName()

            ));

            if (historyAllStarsProfile.isDead()) {
                lore.add(" ");
                lore.add("§8┃ Status:");
                UUID killer = historyAllStarsProfile.getDeathData().getUniqueId();
                if (!killer.equals(new UUID(0, 0))) {
                    lore.add(" §8» §7Tueur: §c" + usernames.get(killer));
                } else {
                    lore.add(" §8» §7Tueur: §cInconnu");
                }
                lore.add(" §8» §7Survie: §c" + TimeUtil.niceTime(historyAllStarsProfile.getDeathData().getTime()));
            }

            lore.add(" ");
            lore.add("§4§l» §c§mCliquez-ici pour y accéder");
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
            builder.setName("§6§lGagnants");
            builder.hideItemFlags();
            List<String> lore = new ArrayList<>(List.of(
                    " ",
                    "§8┃ Informations:",
                    " §8» §7Gagnants: §a" + historyData.getHistory().getWinData().getCampName(),
                    " "
            ));

            lore.add(" §8» §7Joueurs:");
            for (UUID winner : historyData.getHistory().getWinData().getWinners()) {
                HistoryAllStarsProfile winnerProfile = historyData.getHistory().getProfile(winner);
                lore.add("  §8» " + winnerProfile.getRoleName().substring(0, 2) + usernames.get(winner) +
                        " §8(" + winnerProfile.getRoleName() + "§8)");
            }

            lore.add(" ");
            lore.add("§4§l» §c§mCliquez-ici pour y accéder");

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

            List<String> lore = List.of(
                    " ",
                    "§8┃ Informations:",
                    " §8» §7Flêches touchées: §a" + historyAllStarsProfile.getArrowHit(),
                    " §8» §7Flêches tirées: §a" + historyAllStarsProfile.getArrowShot(),
                    " §8» §7Dégâts infligés: §c" + getFormat(historyAllStarsProfile.getDamageDealt()) + " ❤",
                    " §8» §7Dégâts reçus: §c" + getFormat(historyAllStarsProfile.getDamageTaken()) + " ❤",
                    " §8» §7Pommes d'or mangées: §e" + historyAllStarsProfile.getGoldenAppleEaten(),
                    " ",
                    "§8┃ Pourcentage:",
                    " §8» §7Flêches touchées: §a" + getRate(historyAllStarsProfile.getArrowHit(), historyAllStarsProfile.getArrowShot()) + "%",
                    " ",
                    "§4§l» §c§mCliquez-ici pour y accéder"
            );

            builder.setLore(lore);
            return builder.toItemStack();
        }

        private String getFormat(double value) {
            DecimalFormat format = new DecimalFormat("##.##");
            return format.format(value);
        }

        private int getRate(int value, int maxValue) {
            if (maxValue == 0) {
                return 0;
            }

            return (int) Math.round((double) value / maxValue * 100.0D);
        }
    }

    private class MiningButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.DIAMOND_PICKAXE);
            builder.setName("§6§lMinage");
            builder.hideItemFlags();

            List<String> lore = List.of(
                    " ",
                    "§8┃ Informations:",
                    " §8» §7Diamonds minés: §a" + historyAllStarsProfile.getMinedDiamonds(),
                    " §8» §7Gold minés: §a" + historyAllStarsProfile.getMinedGold(),
                    " ",
                    "§4§l» §c§mCliquez-ici pour y accéder"
            );

            builder.setLore(lore);
            return builder.toItemStack();
        }
    }

    private class KillsButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.DIAMOND_SWORD);
            builder.setName("§6§lTués");
            builder.hideItemFlags();

            List<String> lore = new ArrayList<>(List.of(
                    " ",
                    "§8┃ Informations:",
                    " §8» §7Tués: §a" + historyAllStarsProfile.getKills(),
                    " §8» §7Assists: §a" + historyAllStarsProfile.getAssists(),
                    " "
            ));

            if (historyAllStarsProfile.getKillData().isEmpty()) {
                lore.add(" §8» §7Joueurs: §cAucun");
            } else {
                lore.add(" §8» §7Joueurs:");
                if (historyAllStarsProfile.getRoleName().equals("§6Eren")) {
                    lore.add("  §8» §7§kzaufgjazejfgiza");
                } else {
                    for (HistoryKillData killData : historyAllStarsProfile.getKillData()) {
                        UUID killer = killData.getUniqueId();
                        HistoryAllStarsProfile killerProfile = historyData.getHistory().getProfile(killer);
                        lore.add("  §8» " + killerProfile.getRoleName().substring(0, 2) + usernames.get(killer) +
                                " §8(" + killerProfile.getRoleName() + "§8) (§e" + TimeUtil.niceTime(killData.getTime()) + "§8)");
                    }
                }
            }

            lore.add(" ");
            lore.add("§4§l» §c§mCliquez-ici pour y accéder");

            builder.setLore(lore);
            return builder.toItemStack();
        }
    }
}
