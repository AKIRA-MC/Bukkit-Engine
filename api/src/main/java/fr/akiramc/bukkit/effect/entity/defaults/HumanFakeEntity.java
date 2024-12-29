package fr.akiramc.bukkit.effect.entity.defaults;

import com.github.retrooper.packetevents.protocol.player.EquipmentSlot;
import com.github.retrooper.packetevents.protocol.player.UserProfile;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityAnimation.EntityAnimationType;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import fr.akiramc.bukkit.effect.entity.FakeEntity;
import fr.akiramc.bukkit.effect.entity.human.HumanEntityState;
import fr.akiramc.bukkit.effect.entity.human.HumanEntityStatus;
import fr.akiramc.bukkit.util.Skin;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

/**
 * Represents a human fake entity.
 */
public interface HumanFakeEntity extends FakeEntity {
    /**
     * Returns the unique id of the fake entity.
     *
     * @return The unique id of the fake entity.
     */
    UUID getUniqueId();

    /**
     * Returns the name of the fake entity.
     *
     * @return If the fake entity has a body alignment.
     */
    boolean isBodyAlignment();

    /**
     * Sets the body alignment of the fake entity.
     *
     * @param bodyAlignment The body alignment to set.
     */
    void setBodyAlignment(boolean bodyAlignment);

    void setHideNameTag(boolean hideNameTag);

    boolean isHideNameTag();

    void setGameProfile(UserProfile gameProfile);

    UserProfile getGameProfile();

    boolean isShowHealth();

    void setShowHealth(boolean showHealth);

    double getHealth();

    void setHealth(double health);

    String getTeamPrefix();

    void setTeamPrefix(String teamPrefix);

    boolean isKeepOnTab();

    void setKeepOnTab(boolean keepOnTab);

    /**
     * Returns the name of the fake entity.
     *
     * @param slot      The equipment slot.
     * @param itemStack The item stack to set.
     */
    void setEquipment(EquipmentSlot slot, ItemStack itemStack);

    /**
     * Returns the item stack of the equipment slot.
     *
     * @param slot The equipment slot.
     * @return The item stack of the equipment slot.
     */
    ItemStack getEquipment(EquipmentSlot slot);

    /**
     * Returns the skin of the fake entity.
     *
     * @param skin The skin to set.
     */
    void setSkin(Skin skin);

    /**
     * Returns the skin id of the fake entity.
     *
     * @param mineSkinId The skin id to set.
     */
    void setSkin(int mineSkinId);

    /**
     * Returns the skin of the fake entity.
     *
     * @param state The state to toggle.
     */
    void toggleState(HumanEntityState state);

    /**
     * Returns if the fake entity has the state.
     *
     * @param state The state to check.
     * @return If the fake entity has the state.
     */
    boolean hasState(HumanEntityState state);

    /**
     * Plays an animation for the fake entity.
     *
     * @param animationType The animation type to play.
     */
    void playAnimation(EntityAnimationType animationType);

    /**
     * Plays a status for the fake entity.
     *
     * @param status The status to play.
     */
    void playStatus(HumanEntityStatus status);

    /**
     * Returns the sleeping state of the fake entity.
     *
     * @param sleeping The sleeping state to set.
     */
    void setSleeping(boolean sleeping);

    /**
     * Sends the death animation for the fake entity.
     */
    void sendDeathAnimation();

    WrapperPlayServerEntityMetadata getMetadataPacket();
}
