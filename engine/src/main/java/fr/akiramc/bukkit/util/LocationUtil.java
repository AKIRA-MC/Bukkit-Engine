package fr.akiramc.bukkit.util;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.List;

public final class LocationUtil {

    private LocationUtil() {
    }

    public static Location getRightSide(Location location, double distance) {
        Location clone = location.clone();
        clone.setPitch(0);
        clone.setYaw(clone.getYaw() + 90);
        clone.add(clone.getDirection().multiply(distance));
        clone.setYaw(location.getYaw());
        return clone;
    }

    public static Location getLeftSide(Location location, double distance) {
        Location clone = location.clone();
        clone.setPitch(0);
        clone.setYaw(clone.getYaw() - 90);
        clone.add(clone.getDirection().multiply(distance));
        clone.setYaw(location.getYaw());
        return clone;
    }

    public static Location getFixedLocation(Location origin, double radius){
        return getFixedLocation(origin, radius, true);
    }

    public static Location getFixedLocation(Location origin, double radius, boolean horizontal) {
        origin = origin.clone();
        if(horizontal) origin.setPitch(0f);
        return origin.add(origin.getDirection().multiply(radius));
    }

    public static Location makeLookLocation(Location from, Location to){
        Location clone = from.clone();
        Vector dirBetweenLocations = to.toVector().subtract(from.toVector());
        clone.setDirection(dirBetweenLocations);
        return clone;
    }

    public static Location getRandomLocation(Location loc1, Location loc2) {
        double x = Math.random() * (loc1.getX() - loc2.getX()) + loc2.getX();
        double y = Math.random() * (loc1.getY() - loc2.getY()) + loc2.getY();
        double z = Math.random() * (loc1.getZ() - loc2.getZ()) + loc2.getZ();
        return new Location(loc1.getWorld(), x, y, z);
    }

    public static boolean isInSide(Location location, Location cornerA, Location cornerB) {
        return location.getX() >= Math.min(cornerA.getX(), cornerB.getX()) && location.getX() <= Math.max(cornerA.getX(), cornerB.getX()) && location.getY() >= Math.min(cornerA.getY(), cornerB.getY()) && location.getY() <= Math.max(cornerA.getY(), cornerB.getY()) && location.getZ() >= Math.min(cornerA.getZ(), cornerB.getZ()) && location.getZ() <= Math.max(cornerA.getZ(), cornerB.getZ());
    }

    public static boolean isInBorder(Location location, WorldBorder border) {
        return isInBorder(location, border.getCenter(), border.getSize());
    }

    public static boolean isInBorder(Location location, Location center, double range) {
        final double x = center.getX();
        final double z = center.getZ();
        final double x2 = location.getX();
        final double z2 = location.getZ();
        return x2 < x + range && z2 < z + range && x2 > x - range && z2 > z - range;
    }

    public static List<Location> createLine(Location from, Location to, double space){

        List<Location> locs = new ArrayList<>();

        if(from.getWorld() != to.getWorld()) return locs;

        double distance = from.distance(to);

        Vector p1 = from.toVector();
        Vector p2 = to.toVector();
        Vector vector = p2.clone().subtract(p1).normalize().multiply(space);

        double covered = 0;

        for (; covered < distance; p1.add(vector)) {
            covered += space;
            locs.add(p1.toLocation(from.getWorld()));
        }

        return locs;

    }

    public static List<Location> createCircle(Location origin, int points, double radius) {

        List<Location> locs = new ArrayList<>();

        for (int i = 0; i < points; i++) {
            double angle = 2 * Math.PI * i / points;
            Location point = origin.clone().add(radius * Math.sin(angle), 0.0d, radius * Math.cos(angle));
            locs.add(point);
        }

        return locs;

    }

    public static List<Location> createParable(Location start, Location end, double height, int points){
        List<Location> locations = new ArrayList<>();
        World world = start.getWorld();
        double startX = start.getX();
        double startY = start.getY();
        double startZ = start.getZ();
        double endX = end.getX();
        double endY = end.getY();
        double endZ = end.getZ();

        for (int i = 0; i <= points; i++) {
            double t = (double) i / points;
            double x = (1 - t) * startX + t * endX;
            double y = (1 - t) * startY + t * endY + height * Math.sin(Math.PI * t);
            double z = (1 - t) * startZ + t * endZ;
            locations.add(new Location(world, x, y, z));
        }
        return locations;
    }

}