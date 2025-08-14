package fr.akiramc.bukkit.server.cosmetic.animation;

import fr.akiramc.bukkit.util.YmlSerializable;
import org.bukkit.configuration.ConfigurationSection;

import java.util.Objects;

public abstract class AnimationPhase implements AnimIdentifiable, YmlSerializable {

    protected String id;

    public AnimationPhase() {
        this(null);
    }

    public AnimationPhase(String id) {
        this.id = id;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        this.id = section.getString("id");
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        section.set("id", id);
    }

    public AnimationPhase setId(String id) {
        this.id = id;
        return this;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof AnimationPhase that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

}
