package fr.akiramc.bukkit.effect.entity.defaults.picture.defaults;

import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureAttribute;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureFakeEntity;
import fr.akiramc.bukkit.util.QuadConsumer;
import fr.akiramc.bukkit.util.TriConsumer;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.awt.image.BufferedImage;

public abstract class Attribute implements PictureAttribute {
    protected int x;
    protected int y;

    private QuadConsumer<PictureFakeEntity, Player, Location, Boolean> interaction;

    public Attribute(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Attribute interaction(QuadConsumer<PictureFakeEntity, Player, Location, Boolean> consumer) {
        interaction = consumer;
        return this;
    }

    public abstract void apply(BufferedImage image);

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean isInteractable(int x, int y) {
        return this.x == x && this.y == y;
    }

    public void onInteract(PictureFakeEntity fakeEntity, Player player, Location location, boolean leftClick) {
        if (interaction != null) {
            interaction.accept(fakeEntity, player, location, leftClick);
        }
    }
}
