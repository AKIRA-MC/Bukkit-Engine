package fr.akiramc.bukkit.server.cosmetic.animation.position;

import org.bukkit.Location;

import java.util.LinkedHashMap;
import java.util.Map;

public class AnimationCoordinate {

    private final Map<ArmorStandPosition, Double> moves = new LinkedHashMap<>();

    public AnimationCoordinate() {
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
