package fr.akiramc.bukkit.effect.entity.defaults;

import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityAnimation.EntityAnimationType;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.human.HumanEntityState;
import fr.akiramc.bukkit.effect.entity.human.HumanEntityStatus;
import fr.akiramc.bukkit.util.Skin;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public interface HumanFakeEntity extends FakeEntity {

    UUID getUniqueId();

    /*
    Body alignment
     */
    boolean isBodyAlignment();

    void setBodyAlignment(boolean bodyAlignment);

    void moveTo(Location location);

    /*
        Equipment
         */
    void setEquipment(EquipmentSlot slot, ItemStack itemStack);

    ItemStack getEquipment(EquipmentSlot slot);

    /*
    Skin
     */
    void setSkin(Skin skin);

    void setSkin(int mineSkinId);

    /*
    States
     */
    void toggleState(HumanEntityState state);

    boolean hasState(HumanEntityState state);

    /*
    Animations
     */
    void playAnimation(EntityAnimationType animationType);

    /*
    Status
     */
    void playStatus(HumanEntityStatus status);

    /*
    Bed
     */
    void setSleeping(boolean sleeping);

    void sendDeathAnimation();
}
