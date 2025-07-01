package fr.akiramc.bukkit.server.cosmetic.animation.task;

import fr.akiramc.bukkit.server.cosmetic.animation.AnimationPhase;

public interface AnimationTask {

    AnimationPhase getPhase();
    boolean isFinished();
    void tick();

}
