package fr.akiramc.bukkit.effect.entity.defaults.picture;

import fr.akiramc.bukkit.effect.entity.FakeEntity;
import org.bukkit.block.BlockFace;

import java.awt.image.BufferedImage;
import java.util.Collection;

public interface PictureFakeEntity extends FakeEntity {
    BufferedImage getImage();

    void setImage(BufferedImage image);

    BlockFace getFacing();

    void setAttributes(Collection<PictureAttribute> attributes);

    Collection<PictureAttribute> getAttributes();
}
