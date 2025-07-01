package fr.akiramc.bukkit.server.cosmetic.animation.task;

import fr.akiramc.bukkit.server.cosmetic.animation.AnimationPhase;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEvent;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.part.AnimationPartTask;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationPositionTask;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public abstract class AnimationTypeManager<A extends AnimationPhase> {

    protected final SingleAnimationPlayer player;
    private final Supplier<Location> centerSupplier;
    protected final AnimationHolder holder;
    protected final List<A> animations = new ArrayList<>();

    private AnimationTask currentTask;
    protected int index = 0;

    public AnimationTypeManager(SingleAnimationPlayer player, Supplier<Location> centerSupplier, AnimationHolder holder, List<A> animations) {
        this.player = player;
        this.centerSupplier = centerSupplier;
        this.holder = holder;
        this.animations.addAll(animations);
    }

    protected abstract AnimationTask createTask(AnimationHolder holder, A animation);

    private void onStart(AnimationTask task){
        AnimationPhase hook = task.getPhase();
        AnimationEvent event = null;
        String id = hook.getId();
        if(task instanceof AnimationPartTask){
            event = AnimationEvent.PHASE_POS_START;
        } else if(task instanceof AnimationPositionTask){
            event = AnimationEvent.PHASE_PART_START;
        }

        if(event != null && id != null)
            this.player.player().eventManager().callEvent(event, id, new AnimationEventContext(this.player.player(), this.holder, this.centerSupplier.get(), hook));
    }

    private void onPlay(AnimationTask task){
        AnimationPhase hook = task.getPhase();
        AnimationEvent event = null;
        String id = hook.getId();
        if(task instanceof AnimationPartTask){
            event = AnimationEvent.PHASE_POS_PLAY;
        } else if(task instanceof AnimationPositionTask){
            event = AnimationEvent.PHASE_PART_PLAY;
        }

        if(event != null && id != null)
            this.player.player().eventManager().callEvent(event, id, new AnimationEventContext(this.player.player(), this.holder, this.centerSupplier.get(), hook));
    }

    private void onEnd(AnimationTask task) {
        AnimationPhase hook = task.getPhase();
        AnimationEvent event = null;
        String id = hook.getId();
        if(task instanceof AnimationPartTask){
            event = AnimationEvent.PHASE_POS_END;
        } else if(task instanceof AnimationPositionTask){
            event = AnimationEvent.PHASE_PART_END;
        }

        if(event != null && id != null)
            this.player.player().eventManager().callEvent(event, id, new AnimationEventContext(this.player.player(), this.holder, this.centerSupplier.get(), hook));
    }

    public void tick() {

        if(currentTask == null || currentTask.isFinished()) {

            if(currentTask != null)
                onEnd(currentTask);

            A phase = animations.get(index);
            currentTask = createTask(holder, phase);;

            /*if(phase instanceof AnimationPhaseTimeOut phaseTimeOut) {
                currentTask = new AnimationTimeOutTask(phaseTimeOut);
            } else {

            }*/

            if(currentTask != null)
                onStart(currentTask);

            index++;
            if(index >= animations.size())
                index = 0;

        } else {
            currentTask.tick();
            onPlay(currentTask);
        }

    }

}
