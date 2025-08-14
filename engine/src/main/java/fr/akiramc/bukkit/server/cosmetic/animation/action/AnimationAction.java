package fr.akiramc.bukkit.server.cosmetic.animation.action;


import fr.akiramc.bukkit.server.cosmetic.animation.AnimIdentifiable;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.util.YmlSerializable;
import org.bukkit.configuration.ConfigurationSection;

import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

public abstract class AnimationAction implements AnimIdentifiable, YmlSerializable {

    private String id;

    public AnimationAction() {
    }

    protected AnimationAction(String id) {
        this.id = id;
    }

    public static AnimationAction of(Consumer<AnimationEventContext> consumer) {
        return of(UUID.randomUUID().toString(), consumer);
    }

    public static AnimationAction of(String id, Consumer<AnimationEventContext> consumer) {
        return new ConsumerAction(id, consumer);

    }

    public abstract void apply(AnimationEventContext context);
    public abstract String getType();

    @Override
    public void loadFromYml(ConfigurationSection section) {
        setId(section.getString("id"));
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        section.set("id", getId());
    }

    @Override
    public String getId() {
        return id;
    }

    public AnimationAction setId(String id) {
        this.id = id;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AnimationAction that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    private static class ConsumerAction extends AnimationAction {

        private final Consumer<AnimationEventContext> consumer;

        public ConsumerAction(String id, Consumer<AnimationEventContext> consumer) {
            super(id);
            this.consumer = consumer;
        }

        @Override
        public void apply(AnimationEventContext context) {
            consumer.accept(context);
        }

        @Override
        public String getType() {
            return null;
        }

        @Override
        public boolean equals(Object o) {
            return o == this;
        }

    }

}
