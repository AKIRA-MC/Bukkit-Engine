package fr.akiramc.bukkit.server.cosmetic;

import fr.akiramc.bukkit.util.YmlSerializable;

public interface CosmeticConfig extends YmlSerializable {

    CosmeticConfig BLANK = new Blank();

    record Blank() implements CosmeticConfig {

        @Override
        public void loadFromYml(org.bukkit.configuration.ConfigurationSection section) {
        }

        @Override
        public void saveToYml(org.bukkit.configuration.ConfigurationSection section) {

        }

    }

}
