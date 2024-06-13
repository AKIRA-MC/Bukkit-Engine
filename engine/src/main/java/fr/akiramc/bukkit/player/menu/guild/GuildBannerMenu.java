package fr.akiramc.bukkit.player.menu.guild;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.pagination.normal.PaginatedMenu;
import fr.akiramc.bukkit.util.item.Heads;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import fr.akiramc.shared.API;
import fr.akiramc.shared.guild.Guild;
import fr.akiramc.shared.guild.modules.banner.ClientGuildBanner;
import fr.akiramc.shared.guild.modules.banner.ClientGuildPattern;
import fr.akiramc.shared.guild.modules.banner.GuildBanner;
import fr.akiramc.shared.guild.modules.banner.GuildPattern;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.DyeColor;
import org.bukkit.Material;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class GuildBannerMenu extends PaginatedMenu {

    private final Menu oldMenu;
    private final Guild guild;
    private final GuildBanner newBanner;

    private DyeColor dyeColor = DyeColor.WHITE;

    private BannerFilter bannerFilter = BannerFilter.PREVIEW;

    public GuildBannerMenu(Menu oldMenu, Guild guild, GuildBanner banner) {
        this.oldMenu = oldMenu;
        this.guild = guild;
        this.newBanner = ((ClientGuildBanner) banner).clone();
        setOldMenu(oldMenu);
    }

    @Override
    public String getPrePaginatedTitle(Player player) {
        return "Bannière";
    }

    @Override
    public Map<Integer, Button> getAllPagesButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        if (bannerFilter == BannerFilter.PREVIEW) {
            Collection<GuildPattern> patterns = newBanner.getPatterns();

            for (GuildPattern pattern : patterns) {
                buttons.put(buttons.size(), new GuildBannerPatternPreview(pattern));
            }
        }

        if (bannerFilter == BannerFilter.DYE_COLOR) {
            for (DyeColor dyeColor : DyeColor.values()) {
                buttons.put(buttons.size(), new DyeColorButton(dyeColor));
            }
        }

        if (bannerFilter == BannerFilter.PATTERN) {
            for (PatternType pattern : PatternType.values()) {
                if (pattern == PatternType.BASE) {
                    continue;
                }
                buttons.put(buttons.size(), new PatternButton(pattern));
            }
        }

        return buttons;
    }

    @Override
    public Map<Integer, Button> getGlobalButtons(Player player) {
        Map<Integer, Button> buttons = new HashMap<>();

        buttons.put(4, new SwitchFilterButton());
        buttons.put(26, new BannerColorButton());
        buttons.put(18, new SaveButton());

        if (bannerFilter == BannerFilter.PREVIEW) {
            if (newBanner.getPatterns().isEmpty()) {
                buttons.put(22, new EmptyButton());
            }
        }

        return buttons;
    }

    @Override
    public boolean isUpdateAfterClick() {
        return true;
    }

    @Override
    public boolean isAutoUpdate() {
        return true;
    }

    private String reformatDyeColor(DyeColor dyeColor) {
        if (dyeColor == DyeColor.WHITE) {
            return "Blanc";
        } else if (dyeColor == DyeColor.ORANGE) {
            return "Orange";
        } else if (dyeColor == DyeColor.MAGENTA) {
            return "Magenta";
        } else if (dyeColor == DyeColor.LIGHT_BLUE) {
            return "Bleu clair";
        } else if (dyeColor == DyeColor.YELLOW) {
            return "Jaune";
        } else if (dyeColor == DyeColor.LIME) {
            return "Vert clair";
        } else if (dyeColor == DyeColor.PINK) {
            return "Rose";
        } else if (dyeColor == DyeColor.GRAY) {
            return "Gris";
        } else if (dyeColor == DyeColor.SILVER) {
            return "Gris clair";
        } else if (dyeColor == DyeColor.CYAN) {
            return "Cyan";
        } else if (dyeColor == DyeColor.PURPLE) {
            return "Violet";
        } else if (dyeColor == DyeColor.BLUE) {
            return "Bleu";
        } else if (dyeColor == DyeColor.BROWN) {
            return "Marron";
        } else if (dyeColor == DyeColor.GREEN) {
            return "Vert";
        } else if (dyeColor == DyeColor.RED) {
            return "Rouge";
        } else if (dyeColor == DyeColor.BLACK) {
            return "Noir";
        }
        return "Inconnu";
    }

    private class EmptyButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Material.INK_SACK).setDurability(1).setName("§c§lAucun Motif").hideItemFlags().setLore(
                    "§7Il n'y a aucun motif",
                    "§7à afficher"
            ).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (clickType == ClickType.LEFT) {
                newBanner.addPattern(new ClientGuildPattern(DyeColor.WHITE.getDyeData(), PatternType.BASE.getIdentifier()));
            }
        }
    }

    @RequiredArgsConstructor
    private class SwitchFilterButton extends Button {

        @Override
        public ItemStack getItem(Player player) {

            List<String> lore = new ArrayList<>(Arrays.asList(
                    "§7Permet de §achanger §7le filtrage du",
                    "§7menu des configurations.",
                    " "
            ));

            for (BannerFilter value : BannerFilter.values()) {
                lore.add(" §8» " + (bannerFilter == value ? "§a" : "§7") + value.getName());
            }
            lore.add(" ");
            lore.add("§f§l» §eCliquez-ici pour changer");

            return new ItemBuilder(Heads.VALIDATE.createItemStack(player)).setName("§a§lFiltrage").hideItemFlags().setLore(lore).toItemStack();

        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            setPage(1);
            if (clickType == ClickType.LEFT) {
                bannerFilter = BannerFilter.next(bannerFilter);
            } else if (clickType == ClickType.RIGHT) {
                bannerFilter = BannerFilter.previous(bannerFilter);
            }
        }
    }

    private class BannerColorButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.BANNER).hideItemFlags();
            List<String> lore = new ArrayList<>();
            builder.setName("§6§lVisuel de la bannière");

            lore.add("§7Voici une §apré-visualisation");
            lore.add("§7de la §bbannière§f.");
            lore.add(" ");
            lore.add("§f§l» §eTouche-Drop: §cRéinitialiser");

            builder.setBannerColor(DyeColor.getByDyeData(newBanner.getDyeColor()));

            Collection<GuildPattern> patterns = newBanner.getPatterns();
            for (GuildPattern pattern : patterns) {
                DyeColor dyeColor = DyeColor.getByDyeData(pattern.getDyeData());
                PatternType patternType = PatternType.getByIdentifier(pattern.getPattern());
                builder.addBannerPattern(new Pattern(dyeColor, patternType));
            }

            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (clickType == ClickType.DROP) {
                newBanner.setDyeColor(DyeColor.WHITE.getDyeData());
                newBanner.setPatterns(new ArrayList<>());
            }
        }
    }

    private class GuildBannerPatternPreview extends Button {

        private final GuildPattern pattern;

        private final DyeColor bannerDyeColor;

        private final DyeColor dyeColor;
        private final PatternType patternType;

        public GuildBannerPatternPreview(GuildPattern pattern) {
            this.pattern = pattern;

            this.bannerDyeColor = DyeColor.getByDyeData(newBanner.getDyeColor());
            this.dyeColor = DyeColor.getByDyeData(pattern.getDyeData());
            this.patternType = PatternType.getByIdentifier(pattern.getPattern());
        }

        @Override
        public ItemStack getItem(Player player) {
            ItemBuilder builder = new ItemBuilder(Material.BANNER);
            builder.setName("§6§l" + reformatDyeColor(dyeColor));

            List<String> lore = new ArrayList<>(Arrays.asList(
                    "§7Permet de §asupprimer §7le motif de",
                    "§7la bannière.",
                    " ",
                    "§f§l» §eTouche-Drop: §cSupprimer"
            ));

            builder.setLore(lore);
            builder.setBannerColor(bannerDyeColor);
            builder.addBannerPattern(new Pattern(dyeColor, patternType));

            builder.hideItemFlags();
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (clickType == ClickType.DROP) {
                newBanner.removePattern(pattern);
            }
        }
    }

    @RequiredArgsConstructor
    private class DyeColorButton extends Button {

        private final DyeColor dyeColor;

        @Override
        public ItemStack getItem(Player player) {

            ItemBuilder builder = new ItemBuilder(Material.WOOL);
            builder.setWoolColor(dyeColor);

            boolean dyeColorSelected = dyeColor == GuildBannerMenu.this.dyeColor;
            String dyeColorName = reformatDyeColor(dyeColor);

            builder.setName("§6§l" + dyeColorName);

            List<String> lore = new ArrayList<>(Arrays.asList(
                    "§7Permet de §achanger §7la couleur de",
                    "§7la bannière.",
                    " "
            ));

            lore.add(" §8» " + (dyeColorSelected ? "§a" : "§7") + dyeColorName);
            lore.add(" ");
            lore.add("§f§l» §eClique-Gauche: §aSélectionner");
            lore.add("§f§l» §eClique-Droit: §aCouleur");

            if (dyeColorSelected) {
                builder.addEnchant(Enchantment.DAMAGE_ALL, 1);
            }

            builder.hideItemFlags();
            builder.setLore(lore);
            return builder.toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            if (clickType == ClickType.LEFT) {
                GuildBannerMenu.this.dyeColor = dyeColor;
            } else if (clickType == ClickType.RIGHT) {
                newBanner.setDyeColor(dyeColor.getDyeData());
            }
        }
    }

    @RequiredArgsConstructor
    private class PatternButton extends Button {

        private final PatternType pattern;

        @Override
        public ItemStack getItem(Player player) {
            List<String> lore = new ArrayList<>();

            lore.add("§7Permet de §achanger §7le motif de");
            lore.add("§7la bannière.");
            lore.add(" ");
            lore.add("§f§l» §eCliquez-ici pour ajouter");

            return new ItemBuilder(Material.BANNER).hideItemFlags()
                    .setBannerColor(DyeColor.getByDyeData(newBanner.getDyeColor()))
                    .addBannerPattern(new Pattern(dyeColor, pattern))
                    .toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {
            newBanner.addPattern(new ClientGuildPattern(dyeColor.getDyeData(), pattern.getIdentifier()));
        }
    }

    private class SaveButton extends Button {

        @Override
        public ItemStack getItem(Player player) {
            return new ItemBuilder(Heads.LIME_PLUS.createItemStack(player)).setName("§e§lSauvegarder").setLore(Arrays.asList(
                    "§7Permet de §asauvegarder §7la configuration",
                    "§7de la bannière.",
                    "",
                    "§f§l» §eCliquez-ici pour sauvegarder"
            )).toItemStack();
        }

        @Override
        public void clicked(Player player, ClickType clickType) {

            GuildBanner banner = guild.getBanner();
            if (banner.equals(newBanner)) {
                return;
            }

            banner.setPatterns(newBanner.getPatterns());
            banner.setDyeColor(newBanner.getDyeColor());

            API.getGuildHandler().saveGuild(guild);
            BukkitAPI.getMenuHandler().openMenu(player, oldMenu);
        }
    }

    @Getter
    @RequiredArgsConstructor
    private enum BannerFilter {
        PREVIEW("Aperçu"),
        DYE_COLOR("Teinture"),
        PATTERN("Motif");

        private final String name;

        public static BannerFilter next(BannerFilter filter) {
            return values()[(filter.ordinal() + 1) % values().length];
        }

        public static BannerFilter previous(BannerFilter filter) {
            if (filter.ordinal() == 0) {
                return values()[values().length - 1];
            }
            return values()[(filter.ordinal() - 1) % values().length];
        }
    }
}
