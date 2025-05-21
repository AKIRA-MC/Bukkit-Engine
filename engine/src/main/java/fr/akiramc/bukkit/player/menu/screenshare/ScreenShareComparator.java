package fr.akiramc.bukkit.player.menu.screenshare;

import fr.akiramc.shared.API;
import fr.akiramc.shared.screenshare.ScreenShare;

import java.util.Comparator;

public class ScreenShareComparator implements Comparator<ScreenShare> {
    @Override
    public int compare(ScreenShare o1, ScreenShare o2) {
        boolean o1Connected = API.getServerHandler().isPlayerOnline(o1.getPlayer());
        boolean o2Connected = API.getServerHandler().isPlayerOnline(o2.getPlayer());

        if (o1Connected && !o2Connected) {
            return -1;
        }

        if (!o1Connected && o2Connected) {
            return 1;
        }

        return o1.getPriority().ordinal() != o2.getPriority().ordinal()
                ? Integer.compare(o1.getPriority().ordinal(), o2.getPriority().ordinal())
                : Long.compare(o1.getAddedAt(), o2.getAddedAt());
    }
}
