package fr.akiramc.bukkit.menu.impl.history.menu.impl.jjk;

import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.defaults.GlassMenu;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.history.data.HistoryData;
import fr.akiramc.shared.history.data.HistoryKillData;
import fr.akiramc.shared.history.defaults.HistoryJJK;
import fr.akiramc.shared.history.profile.defaults.HistoryJJKProfile;
import fr.akiramc.shared.util.TimeUtil;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.SkullType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.text.DecimalFormat;
import java.util.*;

@RequiredArgsConstructor
public class HistoryJJKInfoMenu extends GlassMenu {

    private final Menu oldMenu;
    private final Map<UUID, String> usernames;
    private final HistoryData<HistoryJJK> historyData;
    private final HistoryJJKProfile historyJJKProfile;

    @Override
    public String getTitle(Player player) {
        return "Historique de " + usernames.get(historyJJKProfile.getUniqueId());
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
        buttons.put(15, new JJKButton());

        buttons.put(22, new BackButton(oldMenu));

        return buttons;
    }

    private class ProfileButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM);
            builder.hideItemFlags();
            builder.setDurability(SkullType.PLAYER.ordinal());

            String name = usernames.get(historyJJKProfile.getUniqueId());
            builder.setSkullOwner(name);
            builder.setName("§6§l" + name);

            List<String> lore = new ArrayList<>(List.of(
                    " ",
                    "§8┃ §7Informations :",
                    " §8» §7Date : §a" + TimeUtil.formatDate(historyData.getTime()),
                    " §8» §7Rôle : §a" + historyJJKProfile.getRoleName()

            ));

            if (historyJJKProfile.isDead()) {
                lore.add(" ");
                lore.add("§8┃ §7Status :");
                UUID killer = historyJJKProfile.getDeathData().getUniqueId();
                if (!killer.equals(new UUID(0, 0))) {
                    lore.add(" §8» §7Tueur : §c" + usernames.get(killer));
                } else {
                    lore.add(" §8» §7Tueur : §cInconnu");
                }
                lore.add(" §8» §7Survie : §c" + TimeUtil.niceTime(historyJJKProfile.getDeathData().getTime()));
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
                    "§8┃ §7Informations :",
                    " §8» §7Gagnants : §a" + historyData.getHistory().getWinData().getCampName(),
                    " "
            ));

            lore.add(" §8» §7Joueurs :");
            for (UUID winner : historyData.getHistory().getWinData().getWinners()) {
                HistoryJJKProfile winnerProfile = historyData.getHistory().getProfile(winner);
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
                    "§8┃ §7Informations :",
                    " §8» §7Flêches touchées : §a" + historyJJKProfile.getArrowHit(),
                    " §8» §7Flêches tirées : §a" + historyJJKProfile.getArrowShot(),
                    " §8» §7Dégâts infligés : §c" + getFormat(historyJJKProfile.getDamageDealt()) + " ❤",
                    " §8» §7Dégâts reçus : §c" + getFormat(historyJJKProfile.getDamageTaken()) + " ❤",
                    " §8» §7Pommes d'or mangées : §e" + historyJJKProfile.getGoldenAppleEaten(),
                    " ",
                    "§8┃ §7Pourcentage :",
                    " §8» §7Flêches touchées : §a" + getRate(historyJJKProfile.getArrowHit(), historyJJKProfile.getArrowShot()) + "%",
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
                    "§8┃ §7Informations :",
                    " §8» §7Diamonds minés : §a" + historyJJKProfile.getMinedDiamonds(),
                    " §8» §7Gold minés : §a" + historyJJKProfile.getMinedGold(),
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
                    "§8┃ §7Informations :",
                    " §8» §7Tués : §a" + historyJJKProfile.getKills(),
                    " §8» §7Assists : §a" + historyJJKProfile.getAssists(),
                    " "
            ));

            if (historyJJKProfile.getKillData().isEmpty()) {
                lore.add(" §8» §7Joueurs : §cAucun");
            } else {
                lore.add(" §8» §7Joueurs :");
                for (HistoryKillData killData : historyJJKProfile.getKillData()) {
                    UUID killer = killData.getUniqueId();
                    HistoryJJKProfile killerProfile = historyData.getHistory().getProfile(killer);
                    lore.add("  §8» " + killerProfile.getRoleName().substring(0, 2) + usernames.get(killer) +
                            " §8(" + killerProfile.getRoleName() + "§8) (§e" + TimeUtil.niceTime(killData.getTime()) + "§8)");
                }
            }

            lore.add(" ");
            lore.add("§4§l» §c§mCliquez-ici pour y accéder");

            builder.setLore(lore);
            return builder.toItemStack();
        }
    }

    private class JJKButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.SKULL_ITEM);
            builder.setDurability(SkullType.PLAYER.ordinal());
            builder.setTexture(Heads.GOJO.getBase());
            builder.setName("§6§lJJK");
            builder.hideItemFlags();

            List<String> lore = List.of(
                    " ",
                    "§8┃ §7Informations :",
                    " §8» §7Extensions données : §a" + historyJJKProfile.getExtensionsGiven(),
                    " §8» §7Extensions reçues : §a" + historyJJKProfile.getExtensionsReceived(),
                    " §8» §7Corps signalés : §a" + historyJJKProfile.getCorpsesReported(),
                    " §8» §7Fléaux Maudits tués : §a" + historyJJKProfile.getCursedSpiritsKills(),
                    " ",
                    "§4§l» §c§mCliquez-ici pour y accéder"
            );

            builder.setLore(lore);
            return builder.toItemStack();
        }
    }
}
