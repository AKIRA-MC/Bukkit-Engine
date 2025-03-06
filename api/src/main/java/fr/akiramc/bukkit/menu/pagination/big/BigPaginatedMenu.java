package fr.akiramc.bukkit.menu.pagination.big;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.menu.Button;
import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.menu.button.BackButton;
import fr.akiramc.bukkit.menu.button.GlassButton;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PotionEffectAddEvent;
import org.bukkit.event.entity.PotionEffectEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * Menu that displays a paginated list of buttons.
 */
public abstract class BigPaginatedMenu extends Menu {
    private int page;
    private int glassColor = 5;
    private Menu oldMenu;

    public BigPaginatedMenu() {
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

    public int getPages(final Player player) {
        final int buttonAmount = this.getAllPagesButtons(player).size();
        if (buttonAmount == 0) {
            return 1;
        }
        return (int) Math.ceil(buttonAmount / 28.0);
    }

    @Override
    public final Map<Integer, Button> getButtons(final Player player) {
        int minIndex = (this.page - 1) * 28;
        int maxIndex = this.page * 28;
        HashMap<Integer, Button> buttons = new HashMap<>();

        for (int i : new int[]{0, 1, 7, 8, 9, 17, 36, 44, 45, 46, 52, 53}) {
            buttons.put(i, new GlassButton(this.getGlassColor()));
        }

        buttons.put(39, new PageButton(-1, this));
        buttons.put(41, new PageButton(1, this));

        for (Map.Entry<Integer, Button> entry : this.getAllPagesButtons(player).entrySet()) {
            int ind = entry.getKey();
            if (ind >= minIndex && ind < maxIndex) {
                ind -= (this.page - 1) * 28;

                if (ind >= 7 && ind <= 13) {
                    ind += 2;
                } else if (ind >= 14 && ind <= 20) {
                    ind += 4;
                } else if (ind >= 21 && ind <= 27) {
                    ind += 6;
                }

                buttons.put(ind + 10, entry.getValue());
            }
        }

        Map<Integer, Button> global = this.getGlobalButtons(player);
        if (global != null) {
            buttons.putAll(global);
        }

        if (this.getOldMenu() != null) {
            buttons.put(49, new BackButton(this.getOldMenu()));
        }

        return buttons;
    }

    public boolean isOnPage(int index) {
        int minIndex = (this.page - 1) * 28;
        int maxIndex = this.page * 28 + 1;
        return index >= minIndex && index < maxIndex;
    }

    public Map<Integer, Button> getGlobalButtons(final Player player) {
        return null;
    }

    public abstract String getPrePaginatedTitle(final Player player);

    public boolean onChangePage(Player player, int newPage) {
        return true;
    }

    public void onPostChangePage(Player player, int newPage) {
    }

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
