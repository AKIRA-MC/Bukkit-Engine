package fr.akiramc.bukkit.server.cosmetic.animation.position;

import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.task.AnimationTask;
import fr.akiramc.bukkit.server.cosmetic.animation.task.AnimationTypeManager;
import fr.akiramc.bukkit.server.cosmetic.animation.task.SingleAnimationPlayer;
import org.bukkit.Location;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class AnimationPositionTaskManager extends AnimationTypeManager<AnimationPosition> {

    //private final Supplier<Location> centerProvider;

    public AnimationPositionTaskManager(SingleAnimationPlayer player, AnimationHolder holder, List<AnimationPosition> animations, Supplier<Location> centerProvider) {
        super(player, centerProvider, holder, animations);
        //this.centerProvider = centerProvider;
        /*this.centerSupplier = () -> {
            Location center = centerProvider.get();
            center = animation.getOffset().apply(center);
            return center;
        };*/

    }

    @Override
    protected AnimationTask createTask(AnimationHolder holder, AnimationPosition animation) {

        Map<ArmorStandPosition, Double> previousPos;
        if(index >= 0) {

            previousPos = new HashMap<>(ArmorStandPosition.values().length);
            for (int i = 0; i < index; i++) {

                AnimationPosition previous = this.animations.get(i);
                for (ArmorStandPosition pos : ArmorStandPosition.values())
                    if(previous.hasMove(pos))
                        previousPos.put(pos, previousPos.getOrDefault(pos, 0.0) + previous.getMove(pos));

            }

        } else
            previousPos = Collections.emptyMap();

        if(animation instanceof AnimationPositionTimeOut timeOut)
            return new AnimationPositionTimeOutTask(holder, previousPos, this.centerSupplier, timeOut);

        return new AnimationPositionTask(holder, previousPos, this.centerSupplier, animation);
    }

}
