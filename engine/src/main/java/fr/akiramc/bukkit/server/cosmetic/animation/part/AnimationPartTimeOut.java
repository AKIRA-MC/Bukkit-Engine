package fr.akiramc.bukkit.server.cosmetic.animation.part;

import fr.akiramc.bukkit.server.cosmetic.animation.timeout.AnimationPhaseTimeOut;
import org.bukkit.configuration.ConfigurationSection;

public class AnimationPartTimeOut extends AnimationPart implements AnimationPhaseTimeOut {

    private int timeOut;

    public AnimationPartTimeOut() {
        this(0);
    }

    public AnimationPartTimeOut(int timeOut) {
        super();
        this.timeOut = timeOut;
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
        return true;
    }

    @Override
    public boolean hasMove(ArmorStandPart part) {
        return true;
    }

    @Override
    public AnimationPartInfo getMove(ArmorStandPart part) {
        return null;
    }

    @Override
    public int getTimeOut() {
        return timeOut;
    }

    @Override
    public AnimationPartTimeOut setTimeOut(int timeOut) {
        this.timeOut = timeOut;
        return this;
    }

}
