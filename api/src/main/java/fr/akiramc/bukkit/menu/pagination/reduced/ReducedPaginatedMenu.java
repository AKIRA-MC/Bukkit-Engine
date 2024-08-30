package fr.akiramc.bukkit.menu.pagination.reduced;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * Menu that displays a paginated list of buttons.
 */
public abstract class ReducedPaginatedMenu extends Menu {
    private int page;
    private int glassColor = 5;
    private Menu oldMenu;

    public ReducedPaginatedMenu() {
        this.page = 1;
        this.setUpdateAfterClick(false);
    }

    @Override
    public String getTitle(final Player player) {
        int maxPages = this.getPages(player);
        return this.getPrePaginatedTitle(player) + (maxPages > 1 ? " (" + this.page + "/" + this.getPages(player) + ")" : "");
    }

    public final void modPage(final Player player, final int mod) {
        this.page += mod;
        this.getButtons().clear();

        BukkitAPI.getMenuHandler().openMenu(player, this);
    }

    public final int getPages(final Player player) {
        final int buttonAmount = this.getAllPagesButtons(player).size();
        if (buttonAmount == 0) {
            return 1;
        }
        return (int) Math.ceil(buttonAmount / 10D);
    }

    @Override
    public final Map<Integer, Button> getButtons(final Player player) {
        int minIndex = (this.page - 1) * 10;
        int maxIndex = this.page * 10;
        HashMap<Integer, Button> buttons = new HashMap<>();

        if (hasHeader()) {
            for (int i : new int[]{0, 1, 7, 8, 9, 17, 27, 35, 36, 37, 43, 44}) {
                buttons.put(i, new GlassButton(this.getGlassColor()));
            }
        } else {
            for (int i : new int[]{0, 1, 7, 8, 9, 17, 18, 26, 27, 28, 34, 35}) {
                buttons.put(i, new GlassButton(this.getGlassColor()));
            }
        }

        buttons.put(hasHeader() ? 39 : 30, new ReducedPageButton(-1, this));
        buttons.put(hasHeader() ? 41 : 32, new ReducedPageButton(1, this));

        for (Map.Entry<Integer, Button> entry : this.getAllPagesButtons(player).entrySet()) {
            int ind = entry.getKey();
            if (ind >= minIndex && ind < maxIndex) {
                ind -= (10 * (this.page - 1)) - (hasHeader() ? 20 : 11);

                if (ind > (hasHeader() ? 24 : 15) && ind <= (hasHeader() ? 29 : 20)) {
                    ind += 4;
                }
                buttons.put(ind, entry.getValue());
            }
        }

        Map<Integer, Button> global = this.getGlobalButtons(player);
        if (global != null) {
            buttons.putAll(global);
        }

        if (this.getOldMenu() != null) {
            buttons.put(hasHeader() ? 40 : 31, new BackButton(this.getOldMenu()));
        }

        return buttons;
    }

    public boolean hasHeader() {
        return true;
    }

    public Map<Integer, Button> getGlobalButtons(final Player player) {
        return null;
    }

    public abstract String getPrePaginatedTitle(final Player player);

    public abstract Map<Integer, Button> getAllPagesButtons(final Player player);

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getGlassColor() {
        return glassColor;
    }

    public void setGlassColor(int glassColor) {
        this.glassColor = glassColor;
    }

    public Menu getOldMenu() {
        return oldMenu;
    }

    public void setOldMenu(Menu oldMenu) {
        this.oldMenu = oldMenu;
    }
}
