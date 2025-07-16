package fr.akiramc.bukkit.server.cosmetic.animation;

import fr.akiramc.bukkit.server.cosmetic.animation.part.AnimationPart;
import fr.akiramc.bukkit.server.cosmetic.animation.part.AnimationPartTimeOut;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationCoordinate;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationPosition;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationPositionTimeOut;
import fr.akiramc.bukkit.util.YmlSerializable;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Accessors(chain = true)
public class Animation implements AnimIdentifiable, YmlSerializable {

    @Getter @Setter
    private String id;

    @Setter
    private AnimationCoordinate offset = new AnimationCoordinate();

    @Getter
    private final List<AnimationPart> partsMoves = new ArrayList<>();
    @Getter
    private final List<AnimationPosition> posMoves = new ArrayList<>();

    public Animation() {
    }

    public Animation(String id) {
        this.id = id;
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {

        this.id = section.getString("id");
        this.offset = new AnimationCoordinate();
        this.offset.loadFromYml(section.getConfigurationSection("offset"));

        ConfigurationSection partsSection = section.getConfigurationSection("parts");
        if (partsSection != null) {
            for (String key : partsSection.getKeys(false)) {
                ConfigurationSection partSection = partsSection.getConfigurationSection(key);
                AnimationPart part = !partSection.contains("time-out") ? new AnimationPart() : new AnimationPartTimeOut();
                part.loadFromYml(partSection);
                registerPartMove(part);
            }
        }

        ConfigurationSection posSection = section.getConfigurationSection("positions");
        if (posSection != null) {
            for (String key : posSection.getKeys(false)) {
                ConfigurationSection posSectionItem = posSection.getConfigurationSection(key);
                AnimationPosition pos = !posSectionItem.contains("time-out") ? new AnimationPosition() : new AnimationPositionTimeOut();
                pos.loadFromYml(posSectionItem);
                registerPosMove(pos);
            }
        }

    }

    @Override
    public void saveToYml(ConfigurationSection section) {

        section.set("id", id);

        ConfigurationSection offsetSection = section.createSection("offset");
        if (offset != null) {
            offset.saveToYml(offsetSection);
        } else {
            offsetSection.set("x", 0);
            offsetSection.set("y", 0);
            offsetSection.set("z", 0);
        }

        if (!partsMoves.isEmpty()) {
            ConfigurationSection partsSection = section.createSection("parts");
            for (AnimationPart part : partsMoves) {
                part.saveToYml(partsSection.createSection(part.getId()));
            }
        }

        if (!posMoves.isEmpty()) {
            ConfigurationSection posSection = section.createSection("positions");
            for (AnimationPosition pos : posMoves) {
                pos.saveToYml(posSection.createSection(pos.getId()));
            }
        }

    }

    public Animation registerPartMove(AnimationPart part){
        this.partsMoves.add(part);
        return this;
    }

    public Animation registerPosMove(AnimationPosition pos){
        this.posMoves.add(pos);
        return this;
    }

    public AnimationCoordinate getOffset() {
        return offset == null ? (offset = new AnimationCoordinate()) : offset;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (!(object instanceof Animation animation)) return false;
        return Objects.equals(id, animation.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

}
