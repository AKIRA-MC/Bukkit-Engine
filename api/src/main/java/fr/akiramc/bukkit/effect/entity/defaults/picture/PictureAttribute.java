package fr.akiramc.bukkit.effect.entity.defaults.picture;

import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.awt.image.BufferedImage;

public interface PictureAttribute {
    int getX();

    int getY();

    void apply(BufferedImage image);

    boolean isInteractable(int x, int y);

    void onInteract(PictureFakeEntity fakeEntity, Player player, Location location, boolean leftClick);
}
