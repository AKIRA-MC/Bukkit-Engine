package fr.akiramc.bukkit.server.cosmetic.animation.task;

import fr.akiramc.bukkit.server.cosmetic.animation.AnimationPhase;

public interface AnimationTask extends Runnable {

    AnimationPhase getPhase();
    boolean isFinished();

}
