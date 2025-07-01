package fr.akiramc.bukkit.server.cosmetic.animation.part;

import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.task.AnimationTask;
import fr.akiramc.bukkit.server.cosmetic.animation.task.AnimationTypeManager;
import fr.akiramc.bukkit.server.cosmetic.animation.task.SingleAnimationPlayer;
import fr.akiramc.bukkit.server.cosmetic.animation.timeout.AnimationPhaseTimeOut;
import fr.akiramc.bukkit.server.cosmetic.animation.timeout.AnimationTimeOutTask;
import org.bukkit.Location;
import org.bukkit.util.Vector;

import java.util.List;
import java.util.function.Supplier;

public class AnimationPartTaskManager extends AnimationTypeManager<AnimationPart> {

    private final ArmorStandPart part;

    public AnimationPartTaskManager(SingleAnimationPlayer player, Supplier<Location> centerSupplier, AnimationHolder holder, List<AnimationPart> animations, ArmorStandPart part) {
        super(player, centerSupplier, holder, animations);
        this.part = part;
    }

    @Override
    protected AnimationTask createTask(AnimationHolder holder, AnimationPart animation) {
        if(animation instanceof AnimationPhaseTimeOut phaseTimeOut)
            return new AnimationTimeOutTask(phaseTimeOut);

        Vector previousVector = null;
        for (int i = index - 1; i >= 0; i--) {

            AnimationPart previous = this.animations.get(i);
            if(!previous.hasMove(this.part)) continue;

            AnimationPart.AnimationPartInfo move = previous.getMove(this.part);
            if(move != null) {
                previousVector = move.getTarget();
                break;
            }

        }

        if(previousVector == null)
            previousVector = holder.getVector(this.part);

        return new AnimationPartTask(holder, previousVector, animation, this.part);
    }

}
