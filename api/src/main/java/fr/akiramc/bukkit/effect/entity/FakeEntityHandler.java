package fr.akiramc.bukkit.effect.entity;

import fr.akiramc.bukkit.effect.entity.defaults.*;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureFakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityWrapper;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;

import java.awt.image.BufferedImage;
import java.util.Collection;

public interface FakeEntityHandler {
    FakeEntity spawnEntity(FakeEntityWrapper entityHandler, Location at);

    BukkitFakeEntity spawnBukkitEntity(EntityType entityType, Location at);

    HologramFakeEntity spawnHologram(Location at, String text);

    HumanFakeEntity spawnHumanEntity(Location at);

    PictureFakeEntity spawnPictureEntity(Location at, BlockFace facing, BufferedImage image);
}
