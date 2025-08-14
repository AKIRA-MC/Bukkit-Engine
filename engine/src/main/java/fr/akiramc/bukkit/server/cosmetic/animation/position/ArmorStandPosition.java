package fr.akiramc.bukkit.server.cosmetic.animation.position;

import fr.akiramc.bukkit.util.LocationUtil;
import org.bukkit.Location;

import java.util.function.BiFunction;

public enum ArmorStandPosition {

    UP((base, v) -> base.clone().add(0, v, 0)),
    DOWN((base, v) -> base.clone().subtract(0, v, 0)),
    LEFT(LocationUtil::getLeftSide),
    RIGHT(LocationUtil::getRightSide),
    FRONT(LocationUtil::getFixedLocation),
    BACK((base, v) -> LocationUtil.getFixedLocation(base, -v)),
    YAW((base, v) -> { // Todo: fix this
        base.setYaw(base.getYaw() + v.floatValue());
        return base;
    }),
    ;

    private final BiFunction<Location, Double, Location> modifier;

    ArmorStandPosition(BiFunction<Location, Double, Location> modifier) {
        this.modifier = modifier;
    }

    public Location modifyLocation(Location base, double value){
        return this.modifier.apply(base, value);
    }

}
