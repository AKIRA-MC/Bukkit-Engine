package fr.akiramc.bukkit.picture;

import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureAttribute;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

import java.awt.image.BufferedImage;
import java.util.Collection;

/**
 * This class a builder used to create a picture more easily.
 */
public class PictureBuilder {
    private final Picture picture;

    /**
     * @param image    The image to display
     * @param location The location of the picture
     * @param facing   The facing of the picture
     */
    public PictureBuilder(BufferedImage image, Location location, BlockFace facing) {
        this.picture = new Picture(image, location, facing);
    }

    /**
     * Sets the visibility handler of the picture
     *
     * @param visibilityHandler The visibility handler of the picture
     * @return The builder
     */
    public PictureBuilder visibility(FakeEntityVisibilityHandler visibilityHandler) {
        picture.setGlobalVisibilityHandler(visibilityHandler);
        return this;
    }

    /**
     * Adds an attribute to the picture
     *
     * @param attribute The attribute to add
     * @return The builder
     */
    public PictureBuilder attribute(PictureAttribute attribute) {
        picture.addAttribute(attribute);
        return this;
    }

    /**
     * Clears all the attributes of the picture
     *
     * @return The builder
     */
    public PictureBuilder clearAttributes() {
        picture.getAttributes().clear();
        return this;
    }

    /**
     * Removes the picture
     *
     * @return The builder
     */
    public PictureBuilder remove() {
        picture.remove();
        return this;
    }

    /**
     * Sets the image of the picture
     *
     * @param image The image to set
     * @return The builder
     */
    public PictureBuilder image(BufferedImage image) {
        picture.setImage(image);
        return this;
    }

    /**
     * Sets the image of the picture and updates it
     *
     * @param image The image to set
     * @return The builder
     */
    public PictureBuilder imageAndUpdate(BufferedImage image) {
        picture.setImageAndUpdate(image);
        return this;
    }

    public Picture builder() {
        picture.render(null);
        return picture;
    }

    /**
     * Builds the picture
     *
     * @param visibilityHandler The visibility handler
     * @return The picture
     */
    public Picture build(FakeEntityVisibilityHandler visibilityHandler) {
        picture.render(visibilityHandler);
        return picture;
    }

    /**
     * Builds the picture and sets the visibility handler to only show the picture to the specified players
     *
     * @param players The players that can see the picture
     * @return The picture
     */
    public Picture buildFor(Collection<Player> players) {
        return build(new FakeEntityVisibilityHandler() {
            @Override
            public boolean isVisibleFor(Player otherPlayer) {
                return players.contains(otherPlayer);
            }
        });
    }
}
