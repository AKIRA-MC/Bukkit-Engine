package fr.akiramc.bukkit.server.cosmetic.animation;

import java.util.Objects;

public class AnimationPhase implements AnimIdentifiable {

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
