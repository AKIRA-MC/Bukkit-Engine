package fr.akiramc.bukkit.server.cosmetic.animation.position;

import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import org.bukkit.Location;

import java.util.Map;
import java.util.function.Supplier;

public class AnimationPositionTimeOutTask extends AnimationPositionTask {

    private int ticks;
    private final int timeOut;

    public AnimationPositionTimeOutTask(AnimationHolder holder, Map<ArmorStandPosition, Double> previousMoves, Supplier<Location> centerProvider, AnimationPositionTimeOut animationPosition) {
        super(holder, previousMoves, centerProvider, animationPosition);
        this.timeOut = animationPosition.getTimeOut();
    }

    @Override
    public boolean isFinished() {
        return this.ticks >= this.timeOut;
    }

    @Override
    public void tick() {

        this.ticks++;

        Location center = this.centerProvider.get();
        Location location = center.clone();
        for (Map.Entry<ArmorStandPosition, Double> entry : this.previousMoves.entrySet()) {
            ArmorStandPosition position = entry.getKey();
            double move = entry.getValue();
            location = position.modifyLocation(location, move);
        }

        this.holder.teleport(location);
    }

}
