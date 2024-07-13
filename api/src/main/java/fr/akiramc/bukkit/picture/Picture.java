package fr.akiramc.bukkit.picture;

import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.effect.entity.FakeEntityHandler;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureAttribute;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureFakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityVisibilityHandler;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * This class is used to create a picture in the world.
 */
public class Picture {
    public static final int PIXELS_PER_FRAME = 128;

    private BufferedImage image;
    private final Location location;
    private final BlockFace facing;

    private FakeEntityVisibilityHandler globalVisibilityHandler;

    private final List<PictureFakeEntity> fakeEntities = new ArrayList<>();

    private final List<PictureAttribute> attributes = new ArrayList<>();

    /**
     * @param image    The image to display
     * @param location The location of the picture
     * @param facing   The facing of the picture
     */
    public Picture(BufferedImage image, Location location, BlockFace facing) {
        this.image = image;
        this.location = location;
        this.facing = facing;
    }

    /**
     * Returns the visibility handler of the picture
     *
     * @return The visibility handler of the picture
     */
    public FakeEntityVisibilityHandler getGlobalVisibilityHandler() {
        return globalVisibilityHandler;
    }

    /**
     * Sets the visibility handler of the picture
     *
     * @param globalVisibilityHandler The visibility handler of the picture
     */
    public void setGlobalVisibilityHandler(FakeEntityVisibilityHandler globalVisibilityHandler) {
        this.globalVisibilityHandler = globalVisibilityHandler;
        for (PictureFakeEntity fakeEntity : fakeEntities) {
            fakeEntity.setVisibilityHandler(globalVisibilityHandler);
        }
    }

    /**
     * Add an attribute to the picture.
     *
     * @param attribute The attribute to add
     */
    public void addAttribute(PictureAttribute attribute) {
        attributes.add(attribute);
    }

    /**
     * Remove an attribute from the picture.
     *
     * @param attribute The attribute to remove
     */
    public void removeAttribute(PictureAttribute attribute) {
        attributes.remove(attribute);
    }

    /**
     * Returns the attributes of the picture
     *
     * @return The attributes of the picture
     */
    public List<PictureAttribute> getAttributes() {
        return attributes;
    }

    /**
     * Removes the picture from the world.
     */
    public void remove() {
        for (PictureFakeEntity fakeEntity : fakeEntities) {
            fakeEntity.remove();
        }
        fakeEntities.clear();
        attributes.clear();
        globalVisibilityHandler = null;
        image = null;
    }

    /**
     * Returns the different fake entities of the picture
     *
     * @return The different fake entities of the picture
     */
    public List<PictureFakeEntity> getFakeEntities() {
        return fakeEntities;
    }

    /**
     * Returns the resized image of the picture
     *
     * @param xSection The x section
     * @param ySection The y section
     * @return The resized image
     */
    private BufferedImage resizedImage(int xSection, int ySection) {
        int width = image.getWidth();
        int height = image.getHeight();

        if (width % PIXELS_PER_FRAME == 0 && height % PIXELS_PER_FRAME == 0) {
            BufferedImage resizedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D graphics = resizedImage.createGraphics();
            graphics.drawImage(image, 0, 0, null);
            graphics.dispose();
            return resizedImage;
        }

        Image resizedImage = image.getScaledInstance(xSection * PIXELS_PER_FRAME, ySection * PIXELS_PER_FRAME, BufferedImage.SCALE_DEFAULT);
        BufferedImage image = new BufferedImage(xSection * PIXELS_PER_FRAME, ySection * PIXELS_PER_FRAME, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.drawImage(resizedImage, 0, 0, null);
        graphics.dispose();
        return image;
    }

    /**
     * Render the picture in the world.
     *
     * @param visibilityHandler The visibility handler of the picture
     */
    protected void render(FakeEntityVisibilityHandler visibilityHandler) {
        int width = image.getWidth();
        int height = image.getHeight();

        int xSection = (int) Math.ceil((double) width / PIXELS_PER_FRAME);
        int ySection = (int) Math.ceil((double) height / PIXELS_PER_FRAME);

        BufferedImage image = resizedImage(xSection, ySection);

        for (PictureAttribute attribute : attributes) {
            attribute.apply(image);
        }

        for (int x = 0; x < xSection; x++) {
            for (int y = 0; y < ySection; y++) {
                BufferedImage sectionImage = image.getSubimage(
                        x * PIXELS_PER_FRAME,
                        y * PIXELS_PER_FRAME,
                        PIXELS_PER_FRAME,
                        PIXELS_PER_FRAME
                );

                Location exactLocation = exactLocation(x, y);
                FakeEntityHandler fakeEntityHandler = BukkitAPI.getEffectHandler().getFakeEntityHandler();
                PictureFakeEntity fakeEntity = fakeEntityHandler.spawnPictureEntity(exactLocation, facing, sectionImage, x, y, visibilityHandler);
                fakeEntity.setAttributes(attributes);
                fakeEntities.add(fakeEntity);
            }
        }
    }

    /**
     * Returns the exact location of the section taking into account the facing of the picture.
     *
     * @param x The x section
     * @param y The y section
     * @return The exact location of the section
     */
    private Location exactLocation(int x, int y) {
        Location sectionLocation = location.clone();
        switch (facing) {
            case NORTH:
                sectionLocation.add(-x, -y, 0);
                break;
            case SOUTH:
                sectionLocation.add(x, -y, 0);
                break;
            case EAST:
                sectionLocation.add(0, -y, -x);
                break;
            case WEST:
                sectionLocation.add(0, -y, x);
                break;
        }
        return sectionLocation;
    }

    /**
     * Returns the image of the picture
     *
     * @param image The image to display
     */
    public void setImage(BufferedImage image) {
        this.image = image;
    }

    /**
     * Returns the image of the picture and update the fake entities
     *
     * @param image The image to display
     */
    public void setImageAndUpdate(BufferedImage image) {
        this.image = image;
        for (PictureFakeEntity fakeEntity : fakeEntities) {
            fakeEntity.setImage(image);
        }
    }

    public void removeFor(Player player) {
        for (PictureFakeEntity fakeEntity : fakeEntities) {
            fakeEntity.removeFor(player);
        }
    }
}
