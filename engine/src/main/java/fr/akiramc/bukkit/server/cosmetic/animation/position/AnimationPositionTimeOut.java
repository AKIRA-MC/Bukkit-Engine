package fr.akiramc.bukkit.server.cosmetic.animation.position;

import fr.akiramc.bukkit.server.cosmetic.animation.timeout.AnimationPhaseTimeOut;

public class AnimationPositionTimeOut extends AnimationPosition implements AnimationPhaseTimeOut {

    private int timeOut;

    AnimationPositionTimeOut(int timeout) {
        super();
        this.timeOut = timeout;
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
