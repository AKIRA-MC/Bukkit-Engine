package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.part.ArmorStandPart;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;

@Accessors(chain = true)
public class StatusAnimationAction extends AnimationAction {

    public static final String TYPE = "status";

    @Getter
    private State arms = State.NOT_SET;
    @Getter
    private State small = State.NOT_SET;
    @Getter
    private State basePlate = State.NOT_SET;
    @Getter
    private State visible = State.NOT_SET;

    private final Map<ArmorStandPart, Vector> parts = new HashMap<>();

    public StatusAnimationAction() {
    }

    public StatusAnimationAction(String id) {
        super(id);
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        super.saveToYml(section);

        section.set("arms", arms.name());
        section.set("small", small.name());
        section.set("base-plate", basePlate.name());
        section.set("visible", visible.name());

        ConfigurationSection partsSection = section.createSection("parts");
        for (Map.Entry<ArmorStandPart, Vector> entry : parts.entrySet()) {
            ConfigurationSection partSection = partsSection.createSection(entry.getKey().name());
            partSection.set("x", entry.getValue().getX());
            partSection.set("y", entry.getValue().getY());
            partSection.set("z", entry.getValue().getZ());
        }

    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        super.loadFromYml(section);

        this.arms = State.of(section.getString("arms"));
        this.small = State.of(section.getString("small"));
        this.basePlate = State.of(section.getString("base-plate"));
        this.visible = State.of(section.getString("visible"));

        ConfigurationSection partsSection = section.getConfigurationSection("parts");
        if (partsSection != null) {
            for (ArmorStandPart part : ArmorStandPart.values()) {
                if (partsSection.contains(part.name())) {
                    ConfigurationSection partSection = partsSection.getConfigurationSection(part.name());
                    if (partSection == null)
                        continue;

                    double x = partSection.getDouble("x", 0);
                    double y = partSection.getDouble("y", 0);
                    double z = partSection.getDouble("z", 0);
                    this.parts.put(part, new Vector(x, y, z));
                }
            }
        }
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void apply(AnimationEventContext context) {
        if(context.isIndependent()) return;

        AnimationHolder holder = context.holder();

        if(this.arms != State.NOT_SET)
            holder.setArms(hasArms().getValue());

        if(this.small != State.NOT_SET)
            holder.setSmall(isSmall().getValue());

        if(this.basePlate != State.NOT_SET)
            holder.setBasePlate(hasBasePlate().getValue());

        if(this.visible != State.NOT_SET)
            holder.setVisible(isVisible().getValue());

        for (Map.Entry<ArmorStandPart, Vector> entry : this.parts.entrySet())
            holder.setVector(entry.getKey(), entry.getValue());

        holder.updateMetaData();
    }

    @Override
    public StatusAnimationAction setId(String id) {
        return (StatusAnimationAction) super.setId(id);
    }

    public State hasArms() {
        return arms;
    }

    public StatusAnimationAction setArms(boolean arms) {
        return setArms(State.of(arms));
    }

    public StatusAnimationAction setArms(State arms) {
        this.arms = arms;
        return this;
    }

    public State isSmall() {
        return small;
    }

    public StatusAnimationAction setSmall(boolean small) {
        return setSmall(State.of(small));
    }

    public StatusAnimationAction setSmall(State small) {
        this.small = small;
        return this;
    }

    public State hasBasePlate() {
        return basePlate;
    }

    public StatusAnimationAction setBasePlate(boolean basePlate) {
        return setBasePlate(State.of(basePlate));
    }

    public StatusAnimationAction setBasePlate(State basePlate) {
        this.basePlate = basePlate;
        return this;
    }

    public State isVisible() {
        return visible;
    }

    public StatusAnimationAction setVisible(boolean visible) {
        return setVisible(State.of(visible));
    }

    public StatusAnimationAction setVisible(State visible) {
        this.visible = visible;
        return this;
    }

    public StatusAnimationAction setPart(ArmorStandPart part, Vector data){
        this.parts.put(part, data);
        return this;
    }

    public Vector getPart(ArmorStandPart part){
        return this.parts.getOrDefault(part, new Vector());
    }

    @Override
    public String toString() {
        return "StatusAnimationAction{" +
                "arms=" + arms +
                ", small=" + small +
                ", basePlate=" + basePlate +
                ", visible=" + visible +
                ", parts=" + parts +
                '}';
    }

    @Getter
    @AllArgsConstructor
    public enum State {

        TRUE(true),
        FALSE(false),
        NOT_SET(null);

        private final Boolean value;

        public static State of(Boolean value){
            return value == null ? NOT_SET : value ? TRUE : FALSE;
        }

        public static State of(String yml) {
            if (yml == null || yml.isEmpty())
                return NOT_SET;

            return switch (yml.toLowerCase()) {
                case "true" -> TRUE;
                case "false" -> FALSE;
                default -> NOT_SET;
            };
        }

    }

}
