package fr.akiramc.bukkit.server.cosmetic.animation.part;

import fr.akiramc.bukkit.server.cosmetic.animation.timeout.AnimationPhaseTimeOut;

public class AnimationPartTimeOut extends AnimationPart implements AnimationPhaseTimeOut {

    private int timeOut;

    AnimationPartTimeOut(int timeOut) {
        super();
        this.timeOut = timeOut;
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
