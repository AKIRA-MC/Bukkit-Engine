package fr.akiramc.bukkit.server.cosmetic.animation.position.freeze;

import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationPosition;
import fr.akiramc.bukkit.server.cosmetic.animation.task.AnimationTask;
import fr.akiramc.bukkit.server.cosmetic.animation.task.AnimationTypeManager;
import fr.akiramc.bukkit.server.cosmetic.animation.task.SingleAnimationPlayer;
import org.bukkit.Location;

import java.util.*;
import java.util.function.Supplier;

public class AnimationPositionFreezeTaskManager extends AnimationTypeManager<AnimationPosition> {

    private final AnimationTask task;

    public AnimationPositionFreezeTaskManager(SingleAnimationPlayer player, AnimationHolder holder, Supplier<Location> centerProvider) {
        super(player, centerProvider, holder, List.of());
        this.task = new AnimationPositionFreezeTask(holder, centerProvider);
    }

    @Override
    public void run() {
        this.task.run();
    }

    @Override
    protected AnimationTask createTask(AnimationHolder holder, AnimationPosition animation) {
        return this.task;
    }

}
