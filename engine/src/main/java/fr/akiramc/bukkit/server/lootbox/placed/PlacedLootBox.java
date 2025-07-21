package fr.akiramc.bukkit.server.lootbox;

import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import fr.akiramc.bukkit.BukkitAPI;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.FakeEntityHandler;
import fr.akiramc.bukkit.effect.entity.defaults.BukkitFakeEntity;
import fr.akiramc.bukkit.effect.entity.handler.FakeEntityInteractionHandler;
import lombok.Getter;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class LootBox extends FakeEntityInteractionHandler {

    @Getter
    private final Location location;
    private final Map<LootBoxPart, BukkitFakeEntity> parts = new HashMap<>();

    private LootBoxAnimation animation;

    public LootBox(Location location) {
        this.location = location;
    }

    @Override
    public void onInteract(FakeEntity fakeEntity, Player player, boolean leftClick) {

        if(this.animation != null && !this.animation.isFinished())
            return;

        this.animation = new LootBoxAnimation(this);
        this.animation.start();

    }

    public void reset() {

        for (Map.Entry<LootBoxPart, BukkitFakeEntity> entry : this.parts.entrySet()) {

            BukkitFakeEntity part = entry.getValue();
            LootBoxPart boxPart = entry.getKey();

            //part.modify(VirtualEquipmentSlot.HELMET, boxPart.getTexture().toItemStack());

            ((ArmorStand) part.getBukkitEntity()).setHelmet(boxPart.getTexture());
            part.updateEquipment(EquipmentSlot.HELMET);

            part.teleport(boxPart.modify(this.location));

        }

    }

    public void spawn() {

        FakeEntityHandler entityManager = BukkitAPI.getEffectHandler().getFakeEntityHandler();
        for (LootBoxPart part : LootBoxPart.values()) {

            Location location = part.modify(this.location);

            BukkitFakeEntity stand = entityManager.spawnBukkitEntity(EntityType.ARMOR_STAND, location);
            stand.setInteractionHandler(this);

            ArmorStand armorStand = stand.getBukkitEntity();
            part.modify(stand, armorStand);


            if(part.getType() != LootBoxPart.Type.PILLAR) {
                armorStand.setHelmet(part.getTexture());
                stand.updateEquipment(EquipmentSlot.HELMET);
            }

            armorStand.setVisible(false);
            stand.updateDataWatcher();

            //stand.modify(VirtualEquipmentSlot.HELMET, part.getTexture().toItemStack());
            //stand.modify(VirtualEntityModifier.ARMOR_STAND_VISIBLE, false);

            this.parts.put(part, stand);
        }

    }

    public void destroy() {
        for (BukkitFakeEntity value : this.parts.values())
            value.remove();
        this.parts.clear();
    }

    Map<LootBoxPart, BukkitFakeEntity> getParts() {
        return parts;
    }

}