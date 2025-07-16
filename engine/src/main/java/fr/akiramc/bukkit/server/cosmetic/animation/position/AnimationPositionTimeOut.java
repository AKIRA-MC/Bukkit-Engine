package fr.akiramc.bukkit.server.cosmetic.animation.position;

import fr.akiramc.bukkit.server.cosmetic.animation.timeout.AnimationPhaseTimeOut;
import org.bukkit.configuration.ConfigurationSection;

public class AnimationPositionTimeOut extends AnimationPosition implements AnimationPhaseTimeOut {

    private int timeOut;

    public AnimationPositionTimeOut() {
        this(0);
    }

    public AnimationPositionTimeOut(int timeout) {
        super();
        this.timeOut = timeout;
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        section.set("id", getId());
        section.set("time-out", timeOut);
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        setId(section.getString("id"));
        this.timeOut = section.getInt("time-out", 0);
    }

    @Override
    public boolean hasAnyMove() {
        return false;
    }

    @Override
    public boolean hasMove(ArmorStandPosition pos) {
        return true;
    }

    @Override
    public double getMove(ArmorStandPosition pos) {
        return 0;
    }

    @Override
    public int getTimeOut() {
        return timeOut;
    }

    @Override
    public AnimationPositionTimeOut setTimeOut(int timeOut) {
        this.timeOut = timeOut;
        return this;
    }

}
