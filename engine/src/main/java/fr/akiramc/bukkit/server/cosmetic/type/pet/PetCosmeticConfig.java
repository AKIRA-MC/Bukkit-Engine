package fr.akiramc.bukkit.server.cosmetic.type.pet;

import fr.akiramc.bukkit.server.cosmetic.CosmeticConfig;
import fr.akiramc.bukkit.server.cosmetic.animation.AnimationPackage;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;

public class PetCosmeticConfig implements CosmeticConfig {

    @Getter
    private EntityType base;

    @Getter
    @Setter
    private double speed = 1;

    private AnimationPackage _package;

    public PetCosmeticConfig() {
    }

    public PetCosmeticConfig(EntityType base, AnimationPackage _package) {
        this.base = base;
        this._package = _package;
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        this.base = EntityType.valueOf(section.getString("base", "PIG").toUpperCase());
        this.speed = section.getDouble("speed", 1.0);
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        section.set("base", base.name());
        section.set("speed", speed);
    }

    public AnimationPackage getPackage() {
        return _package;
    }

    @Override
    public String toString() {
        return "PetCosmeticConfig{" +
                "base=" + base +
                ", speed=" + speed +
                ", _package=" + _package +
                '}';
    }
}
