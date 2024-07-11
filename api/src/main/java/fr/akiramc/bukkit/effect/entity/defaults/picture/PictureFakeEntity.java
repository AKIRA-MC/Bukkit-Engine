package fr.akiramc.bukkit.effect.entity.defaults.picture;

import fr.akiramc.bukkit.effect.entity.FakeEntity;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

import java.awt.image.BufferedImage;
import java.util.Collection;

/**
 * Represents a picture fake entity.
 */
public interface PictureFakeEntity extends FakeEntity {
    /**
     * Gets the buffered image of the entity.
     *
     * @return The image of the entity.
     */
    BufferedImage getImage();

    /**
     * Sets the buffered image of the entity.
     *
     * @param image The image to set.
     */
    void setImage(BufferedImage image);

    /**
     * Gets the facing of the entity.
     *
     * @return The facing of the entity.
     */
    BlockFace getFacing();

    /**
     * Sets the facing of the entity.
     *
     * @param attributes The attributes to set.
     */
    void setAttributes(Collection<PictureAttribute> attributes);

    /**
     * Gets the attributes of the entity.
     *
     * @return The attributes of the entity.
     */
    Collection<PictureAttribute> getAttributes();

    void removeFor(Player player);
}
