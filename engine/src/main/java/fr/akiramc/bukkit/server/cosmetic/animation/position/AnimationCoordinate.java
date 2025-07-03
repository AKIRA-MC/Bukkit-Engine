package fr.akiramc.bukkit.server.cosmetic.animation.position;

import fr.akiramc.bukkit.util.YmlSerializable;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

import java.util.LinkedHashMap;
import java.util.Map;

public class AnimationCoordinate implements YmlSerializable {

    private final Map<ArmorStandPosition, Double> moves = new LinkedHashMap<>();

    public AnimationCoordinate() {
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        for (ArmorStandPosition position : ArmorStandPosition.values()) {
            double distance = section.getDouble(position.name(), 0d);
            setDistance(position, distance);
        }
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        for (ArmorStandPosition position : ArmorStandPosition.values()) {
            double distance = this.moves.getOrDefault(position, 0d);
            section.set(position.name(), distance);
        }
    }

    public Location apply(Location on){
        Location location = on.clone();
        for (Map.Entry<ArmorStandPosition, Double> entry : this.moves.entrySet())
            location = entry.getKey().modifyLocation(location, entry.getValue());
        return location;
    }

    public boolean hasAnyMove(){
        return !this.moves.isEmpty();
    }

    public boolean hasMove(ArmorStandPosition pos){
        return this.moves.containsKey(pos);
    }

    public AnimationCoordinate setDistance(ArmorStandPosition pos, double distance){
        this.moves.put(pos, distance);
        return this;
    }

    public double getDistance(ArmorStandPosition pos){
        return this.moves.getOrDefault(pos, 0d);
    }

}
