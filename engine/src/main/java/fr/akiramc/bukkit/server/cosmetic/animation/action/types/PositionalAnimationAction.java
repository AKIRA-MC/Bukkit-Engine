package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationCoordinate;
import fr.akiramc.bukkit.server.cosmetic.animation.position.ArmorStandPosition;
import fr.akiramc.bukkit.util.YmlSerializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import java.util.function.Supplier;

public abstract class PositionalAnimationAction extends AnimationAction {

    protected AnimationCoordinate offset = new AnimationCoordinate();
    @Getter
    protected boolean relativeAs = false;

    public PositionalAnimationAction() {
    }

    protected PositionalAnimationAction(String id) {
        super(id);
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        super.loadFromYml(section);
        this.offset.loadFromYml(section.getConfigurationSection("offset"));
        this.relativeAs = section.getBoolean("relative-to-armor-stand", false);
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        super.saveToYml(section);

        section.set("offset", YmlSerializable.getSection(section, "offset"));
        section.set("relative-to-armor-stand", relativeAs);
    }

    public PositionalAnimationAction setDistance(ArmorStandPosition position, double dist) {
        this.offset.setDistance(position, dist);
        return this;
    }

    @Override
    public PositionalAnimationAction setId(String id) {
        return (PositionalAnimationAction) super.setId(id);
    }

    public double getDistance(ArmorStandPosition position){
        return this.offset.getDistance(position);
    }

    public PositionalAnimationAction setRelativeAs(boolean relativeAs) {
        this.relativeAs = relativeAs;
        return this;
    }

    protected Location position(AnimationEventContext context) {
        Location center = this.relativeAs && context.holder() != null ? context.holder().getLocation() : context.center().clone();
        center = this.offset.apply(center);
        return center;
    }

    @Accessors(chain = true)
    public static abstract class PositionalDataAction<T extends YmlSerializable> extends PositionalAnimationAction {

        @Getter @Setter
        protected T data;
        private final Supplier<T> dataSupplier;

        public PositionalDataAction(Supplier<T> dataSupplier) {
            this.dataSupplier = dataSupplier;
        }

        public PositionalDataAction(String id, Supplier<T> dataSupplier) {
            super(id);
            this.dataSupplier = dataSupplier;
        }

        @Override
        public void loadFromYml(ConfigurationSection section) {
            super.loadFromYml(section);
            if (section.isConfigurationSection("data")) {
                this.data = dataSupplier.get();
                this.data.loadFromYml(section.getConfigurationSection("data"));
            }
        }

        @Override
        public void saveToYml(ConfigurationSection section) {
            super.saveToYml(section);
            if (this.data != null) {
                ConfigurationSection dataSection = section.createSection("data");
                this.data.saveToYml(dataSection);
            }
        }

        @Override
        public PositionalDataAction<T> setId(String id) {
            return (PositionalDataAction<T>) super.setId(id);
        }

    }

}
