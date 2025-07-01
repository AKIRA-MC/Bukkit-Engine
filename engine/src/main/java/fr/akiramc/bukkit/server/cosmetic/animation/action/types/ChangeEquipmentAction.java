package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationActionType;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.util.data.ItemStackData;
import org.bukkit.inventory.EquipmentSlot;

public class ChangeEquipmentAction extends AnimationAction {

    private EquipmentSlot slot;
    private ItemStackData itemStack;

    public ChangeEquipmentAction() {
        super(AnimationActionType.CHANGE_EQUIPMENT);
    }

    @Override
    public void apply(AnimationEventContext context) {
        if(context.isIndepedant()) return;

        try {

            AnimationHolder holder = context.holder();
            holder.setEquipment(slot, itemStack.toItemStack());

            /*EntityEquipment equipment = holder.getEquipment();

            Method method = equipment.getClass().getDeclaredMethod("setEquipment", int.class, ItemStack.class);
            method.setAccessible(true);

            method.invoke(equipment, this.slot, this.itemStack != null ? this.itemStack.toItemStack() : null);*/

        } catch (Exception e){
            e.printStackTrace();
        }

    }

    public EquipmentSlot getSlot() {
        return slot;
    }

    public ChangeEquipmentAction setSlot(EquipmentSlot slot) {
        this.slot = slot;
        return this;
    }

    public ItemStackData getItemStack() {
        return itemStack;
    }

    public ChangeEquipmentAction setItemStack(ItemStackData itemStack) {
        this.itemStack = itemStack;
        return this;
    }

}
