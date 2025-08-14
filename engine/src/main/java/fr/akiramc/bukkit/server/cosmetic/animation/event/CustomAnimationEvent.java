package fr.akiramc.bukkit.server.cosmetic.animation.event;

import java.util.Objects;

final class CustomAnimationEvent implements AnimationEvent {

    private final String id;

    public CustomAnimationEvent(String id) {
        this.id = id;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof CustomAnimationEvent that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

}
