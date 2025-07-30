package fr.akiramc.bukkit.server.cosmetic.type.pet;

import fr.akiramc.bukkit.server.cosmetic.CosmeticConfig;
import fr.akiramc.bukkit.server.cosmetic.animation.Animation;
import fr.akiramc.bukkit.server.cosmetic.animation.AnimationTemplate;
import fr.akiramc.bukkit.server.cosmetic.animation.action.types.EquipmentAnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.action.types.StartTimerAnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.action.types.StatusAnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationListener;
import fr.akiramc.bukkit.server.cosmetic.animation.event.BuiltinAnimationEvent;
import fr.akiramc.bukkit.server.cosmetic.animation.part.AnimationPart;
import fr.akiramc.bukkit.server.cosmetic.animation.part.ArmorStandPart;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationPosition;
import fr.akiramc.bukkit.server.cosmetic.animation.position.ArmorStandPosition;
import fr.akiramc.bukkit.util.item.ItemBuilder;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.util.Vector;

@Getter
public class PetCosmeticConfig implements CosmeticConfig {

    private EntityType base;

    @Setter
    private double speed = 1;

    private AnimationTemplate template;

    public PetCosmeticConfig() {
    }

    public PetCosmeticConfig(EntityType base, AnimationTemplate template) {
        this.base = base;
        this.template = template;
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        this.base = EntityType.valueOf(section.getString("base", "PIG").toUpperCase());
        this.speed = section.getDouble("speed", 1.0);

        ConfigurationSection templateSection = section.getConfigurationSection("template");
        if (templateSection != null) {
            this.template = new AnimationTemplate();
            this.template.loadFromYml(templateSection);
        }
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        section.set("base", base.name());
        section.set("speed", speed);

        ConfigurationSection templateSection = section.createSection("template");
        if (template != null) {
            template.saveToYml(templateSection);
        }
    }

    @Override
    public String toString() {
        return "PetCosmeticConfig{" +
                "base=" + base +
                ", speed=" + speed +
                ", template=" + template +
                '}';
    }

}
