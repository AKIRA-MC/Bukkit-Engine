package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.data.ItemStackData;
import fr.akiramc.bukkit.util.YmlSerializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

@Getter
@Accessors(chain = true)
public class EquipmentAnimationAction extends AnimationAction {

    public static final String TYPE = "equipment";

    @Setter
    private EquipmentSlot slot;

    private ItemStackData display;

    public EquipmentAnimationAction() {
    }

    public EquipmentAnimationAction(String id) {
        super(id);
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        super.loadFromYml(section);

        this.slot = EquipmentSlot.valueOf(section.getString("slot", "HAND"));
        this.display = new ItemStackData();
        this.display.loadFromYml(section.getConfigurationSection("display"));
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        super.saveToYml(section);

        section.set("slot", slot.name());

        ConfigurationSection displaySection = section.createSection("display");
        if (display != null) {
            display.saveToYml(displaySection);
        }

    }

    public EquipmentAnimationAction setDisplay(ItemStackData display) {
        this.display = display;
        return this;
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
