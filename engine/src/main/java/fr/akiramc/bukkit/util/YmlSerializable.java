package fr.akiramc.bukkit.util;

import org.bukkit.configuration.ConfigurationSection;

public interface YmlSerializable {

    void loadFromYml(ConfigurationSection section);
    void saveToYml(ConfigurationSection section);

    static ConfigurationSection getSection(ConfigurationSection section, String key) {
        return section.isConfigurationSection(key) ? section.getConfigurationSection(key) : section.createSection(key);
    }

}
