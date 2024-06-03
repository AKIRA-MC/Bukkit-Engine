package fr.akiramc.bukkit.effect.entity;

import fr.akiramc.bukkit.effect.entity.defaults.BukkitFakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.HologramFakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.HumanFakeEntity;
import fr.akiramc.bukkit.effect.entity.defaults.picture.PictureFakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityWrapper;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.EntityType;

import java.awt.image.BufferedImage;

public interface FakeEntityHandler {
    FakeEntity spawnEntity(FakeEntityWrapper entityHandler, Location at);

    BukkitFakeEntity spawnBukkitEntity(EntityType entityType, Location at);

    HologramFakeEntity spawnHologram(Location at, String text);

    HumanFakeEntity spawnHumanEntity(Location at);

    PictureFakeEntity spawnPictureEntity(Location at, BlockFace facing, BufferedImage image);
}
