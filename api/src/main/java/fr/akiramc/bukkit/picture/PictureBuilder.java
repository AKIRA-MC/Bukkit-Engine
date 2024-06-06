package fr.akiramc.bukkit.picture;

import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureAttribute;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureFakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

import java.awt.image.BufferedImage;
import java.util.Collection;

public class PictureBuilder {

    private final Picture picture;

    public PictureBuilder(BufferedImage image, Location location, BlockFace facing) {
        this.picture = new Picture(image, location, facing);
    }

    public PictureBuilder visibility(FakeEntityVisibilityHandler visibilityHandler) {
        picture.setGlobalVisibilityHandler(visibilityHandler);
        return this;
    }

    public PictureBuilder attribute(PictureAttribute attribute) {
        picture.addAttribute(attribute);
        return this;
    }

    public PictureBuilder clearAttributes() {
        picture.getAttributes().clear();
        return this;
    }

    public PictureBuilder remove() {
        picture.remove();
        return this;
    }

    public PictureBuilder image(BufferedImage image) {
        picture.setImage(image);
        return this;
    }

    public PictureBuilder imageAndUpdate(BufferedImage image) {
        picture.setImageAndUpdate(image);
        return this;
    }

    public Picture build() {
        picture.render();
        return picture;
    }

    public Picture buildFor(Collection<Player> players) {
        Picture picture = build();
        picture.setGlobalVisibilityHandler(new FakeEntityVisibilityHandler() {
            @Override
            public boolean isVisibleFor(Player otherPlayer) {
                return players.contains(otherPlayer);
            }
        });
        return picture;
    }
}
