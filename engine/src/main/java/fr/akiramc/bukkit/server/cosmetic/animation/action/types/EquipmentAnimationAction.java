package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.data.ItemStackData;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

@Accessors(chain = true)
public class EquipmentAnimationAction extends AnimationAction {

    public static final String TYPE = "equipment";

    @Getter @Setter
    private EquipmentSlot slot;

    @Getter @Setter
    private ItemStackData display;

    public EquipmentAnimationAction() {
    }

    public EquipmentAnimationAction(String id) {
        super(id);
    }

    public EquipmentAnimationAction setDisplay(ItemStack itemStack) {
        this.display = new ItemStackData(itemStack);
        return this;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void apply(AnimationEventContext context) {
        if(context.isIndependent()) return;

        AnimationHolder holder = context.holder();
        holder.setEquipment(slot, this.display.toItemStack());

    }

    @Override
    public EquipmentAnimationAction setId(String id) {
        return (EquipmentAnimationAction) super.setId(id);
    }

    @Override
    public String toString() {
        return "EquipmentAnimationAction{" +
                "slot=" + slot +
                ", display=" + display +
                '}';
    }

}
