package fr.akiramc.bukkit.server.cosmetic.animation.timeout;

import fr.akiramc.bukkit.server.cosmetic.animation.AnimationPhase;
import fr.akiramc.bukkit.server.cosmetic.animation.task.AnimationTask;

public class AnimationTimeOutTask implements AnimationTask {

    private final AnimationPhase phase;
    private final AnimationPhaseTimeOut phaseTimeOut;

    private final int timeOut;
    private int ticks;

    public AnimationTimeOutTask(AnimationPhaseTimeOut phase) {
        if(!(phase instanceof AnimationPhase))
            throw new IllegalArgumentException("Phase must be an instance of AnimationPhase");
        this.phase = (AnimationPhase) phase;
        this.phaseTimeOut = phase;
        this.timeOut = phaseTimeOut.getTimeOut();
    }

    public <A extends AnimationPhase & AnimationPhaseTimeOut> AnimationTimeOutTask(A phase) {
        this.phase = phase;
        this.phaseTimeOut = phase;
        this.timeOut = phaseTimeOut.getTimeOut();
    }

    @Override
    public AnimationPhase getPhase() {
        return phase;
    }

    @Override
    public boolean isFinished() {
        return ticks >= timeOut;
    }

    @Override
    public void tick() {
        ticks++;
    }

}
