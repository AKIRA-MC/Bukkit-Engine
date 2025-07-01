package fr.akiramc.bukkit.server.cosmetic.type.mount;

import fr.akiramc.bukkit.server.cosmetic.CosmeticConfig;
import fr.akiramc.bukkit.server.cosmetic.type.mount.creator.MountEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class MountCosmeticConfig implements CosmeticConfig {

    private MountEntity.Config controls = new MountEntity.Config();

    @Override
    public void loadFromYml(ConfigurationSection section) {
        ConfigurationSection controlsSection = section.getConfigurationSection("controls");
        this.controls = new MountEntity.Config();
        this.controls.loadFromYml(controlsSection);
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        ConfigurationSection controlsSection = section.createSection("controls");
        controls.saveToYml(controlsSection);
        section.set("controls", controlsSection);
    }

    @NoArgsConstructor
    @AllArgsConstructor
    @Getter
    public static class Simple extends MountCosmeticConfig {

        private EntityType type;

        @Override
        public void loadFromYml(ConfigurationSection section) {
            super.loadFromYml(section);
            this.type = EntityType.valueOf(section.getString("type", "PIG").toUpperCase());
        }

        @Override
        public void saveToYml(ConfigurationSection section) {
            super.saveToYml(section);
            section.set("type", type.name());
        }

    }

}
