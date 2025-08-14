package fr.akiramc.bukkit.server.cosmetic;

import fr.akiramc.bukkit.server.cosmetic.data.ItemStackData;
import fr.akiramc.bukkit.server.cosmetic.type.CosmeticType;
import fr.akiramc.bukkit.util.YmlSerializable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;

import java.lang.reflect.Constructor;
import java.util.Objects;

@NoArgsConstructor
public class CosmeticItem implements YmlSerializable {

    @Getter
    private String id;
    @Getter
    private String name;

    @Getter
    private ItemStackData icon;

    @Getter
    private CosmeticCategory category;
    @Getter
    private CosmeticType type;

    private ConfigurationSection config;

    public CosmeticItem(String id, String name, ItemStackData icon, CosmeticCategory category, CosmeticType type, CosmeticConfig config) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.category = category;
        this.type = type;

        MemoryConfiguration section = new MemoryConfiguration();
        config.saveToYml(section);
        this.config = section;
    }

    public <C extends CosmeticConfig> C getConfig(Class<C> type) {
        try {
            Constructor<? extends C> constructor = type.getDeclaredConstructor();
            constructor.setAccessible(true);
            C instance = constructor.newInstance();

            instance.loadFromYml(config);
            return instance;
        } catch (Exception e){
            throw new RuntimeException("Failed to get config for cosmetic item " + id, e);
        }
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        this.id = section.getString("id");
        this.name = section.getString("name");

        this.icon = new ItemStackData(Material.STONE);
        if(section.isConfigurationSection("icon"))
            this.icon.loadFromYml(section.getConfigurationSection("icon"));

        String categoryId = section.getString("category");
        this.category = CosmeticCategory.getById(categoryId);
        if (this.category == null)
            throw new IllegalArgumentException("Invalid category ID: " + categoryId);

        String typeId = section.getString("type");
        this.type = CosmeticType.getById(typeId);
        if (this.type == null)
            throw new IllegalArgumentException("Invalid type ID: " + typeId);

        this.config = section.getConfigurationSection("config");
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        section.set("id", id);
        section.set("name", name);

        ConfigurationSection iconSection = section.createSection("icon");
        if (icon != null)
            icon.saveToYml(iconSection);

        section.set("category", category.getId());
        section.set("type", type.getId());

        if (config != null)
            section.set("config", config);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CosmeticItem that)) return false;
        return Objects.equals(id, that.id) && category == that.category;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, category);
    }

}
