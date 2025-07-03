package fr.akiramc.bukkit.server.cosmetic.animation.position;

import fr.akiramc.bukkit.server.cosmetic.animation.AnimationPhase;
import fr.akiramc.bukkit.util.YmlSerializable;
import org.bukkit.configuration.ConfigurationSection;

public class AnimationPosition extends AnimationPhase {

    private AnimationCoordinate coordinate = new AnimationCoordinate();
    private int delay;

    public AnimationPosition() {
        super(null);
    }

    public AnimationPosition(String id) {
        super(id);
    }

    public static AnimationPositionTimeOut timeOut(int timeOut){
        return new AnimationPositionTimeOut(timeOut);
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        setId(section.getString("id"));
        this.delay = section.getInt("delay", 0);
        this.coordinate.loadFromYml(section.getConfigurationSection("coordinate"));
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        section.set("id", getId());
        section.set("delay", delay);

        ConfigurationSection coordinateSection = section.createSection("coordinate");
        coordinate.saveToYml(coordinateSection);
    }

    public boolean hasAnyMove(){
        return coordinate.hasAnyMove();
    }

    public boolean hasMove(ArmorStandPosition pos){
        return coordinate.hasMove(pos);
    }

    public AnimationPosition setMove(ArmorStandPosition pos, double distance){
        this.coordinate.setDistance(pos, distance);
        return this;
    }

    public double getMove(ArmorStandPosition pos){
        return this.coordinate.getDistance(pos);
    }

    public int getDelay() {
        return delay;
    }

    public AnimationPosition setDelay(int delay) {
        this.delay = delay;
        return this;
    }

    @Override
    public AnimationPosition setId(String id) {
        return (AnimationPosition) super.setId(id);
    }

    public AnimationCoordinate getCoordinate() {
        return coordinate;
    }

    @Override
    public String toString() {
        return "AnimationPosition{" +
                "moves=" + coordinate +
                ", delay=" + delay +
                '}';
    }

}
