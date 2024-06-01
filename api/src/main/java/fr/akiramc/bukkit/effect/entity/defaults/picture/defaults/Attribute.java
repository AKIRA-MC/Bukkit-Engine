package fr.akiramc.bukkit.effect.entity.defaults.picture.defaults;

import com.google.common.collect.Table;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureAttribute;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureFakeEntity;
import fr.akiramc.bukkit.util.TriConsumer;
import org.bukkit.entity.Player;

import java.awt.image.BufferedImage;
import java.util.function.Consumer;

public abstract class Attribute implements PictureAttribute {
    protected int x;
    protected int y;

    private TriConsumer<PictureFakeEntity, Player, Boolean> interaction;

    public Attribute(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Attribute interaction(TriConsumer<PictureFakeEntity, Player, Boolean> consumer) {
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

    public void onInteract(PictureFakeEntity fakeEntity, Player player, boolean leftClick) {
        if (interaction != null) {
            interaction.accept(fakeEntity, player, leftClick);
        }
    }
}
