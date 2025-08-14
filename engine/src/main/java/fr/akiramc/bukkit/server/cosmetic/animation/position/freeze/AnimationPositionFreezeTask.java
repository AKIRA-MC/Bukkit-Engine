package fr.akiramc.bukkit.server.cosmetic.animation.position.freeze;

import fr.akiramc.bukkit.server.cosmetic.animation.AnimationPhase;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationPosition;
import fr.akiramc.bukkit.server.cosmetic.animation.task.AnimationTask;
import org.bukkit.Location;

import java.util.function.Supplier;

class AnimationPositionFreezeTask implements AnimationTask {

    private static final AnimationPhase FREEZE = new AnimationPosition("freeze");

    private final AnimationHolder holder;
    private final Supplier<Location> centerProvider;

    public AnimationPositionFreezeTask(AnimationHolder holder, Supplier<Location> centerProvider) {
        this.holder = holder;
        this.centerProvider = centerProvider;
    }

    @Override
    public boolean isFinished() {
        return false;
    }

    @Override
    public AnimationPhase getPhase() {
        return FREEZE;
    }

    @Override
    public void run() {
        Location location = this.centerProvider.get();
        this.holder.teleport(location);
    }

}
