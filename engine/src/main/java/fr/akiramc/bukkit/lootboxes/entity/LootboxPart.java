package fr.akiramc.bukkit.lootboxes.entity;

import fr.akiramc.bukkit.effect.entity.defaults.BukkitFakeEntity;
import org.bukkit.block.BlockFace;

public record LootboxPart(BukkitFakeEntity fakeEntity, BlockFace blockFace) {

}
