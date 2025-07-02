package fr.akiramc.bukkit.server.cosmetic.animation.task;

import fr.akiramc.bukkit.server.cosmetic.animation.AnimationPhase;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEvent;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.event.BuiltinAnimationEvent;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.part.AnimationPartTask;
import fr.akiramc.bukkit.server.cosmetic.animation.position.AnimationPositionTask;
import org.bukkit.Location;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public abstract class AnimationTypeManager<A extends AnimationPhase> implements Runnable {

    protected final SingleAnimationPlayer player;
    protected final Supplier<Location> centerSupplier;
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

    public void destroy() {
        this.animations.clear();
    }

    private void onStart(AnimationTask task){
        AnimationPhase hook = task.getPhase();
        AnimationEvent event = null;
        String id = hook.getId();
        if(task instanceof AnimationPartTask){
            event = BuiltinAnimationEvent.PHASE_PART_START;
        } else if(task instanceof AnimationPositionTask){
            event = BuiltinAnimationEvent.PHASE_POS_START;
        }

        if(event != null && id != null)
            this.player.player().eventManager().callEvent(event, id, new AnimationEventContext(this.player.player(), this.holder, this.centerSupplier.get(), hook));
    }

    private void onPlay(AnimationTask task){
        AnimationPhase hook = task.getPhase();
        AnimationEvent event = null;
        String id = hook.getId();
        if(task instanceof AnimationPartTask){
            event = BuiltinAnimationEvent.PHASE_PART_PLAY;
        } else if(task instanceof AnimationPositionTask){
            event = BuiltinAnimationEvent.PHASE_POS_PLAY;
        }

        if(event != null && id != null)
            this.player.player().eventManager().callEvent(event, id, new AnimationEventContext(this.player.player(), this.holder, this.centerSupplier.get(), hook));
    }

    private void onEnd(AnimationTask task) {
        AnimationPhase hook = task.getPhase();
        AnimationEvent event = null;
        String id = hook.getId();
        if(task instanceof AnimationPartTask){
            event = BuiltinAnimationEvent.PHASE_PART_END;
        } else if(task instanceof AnimationPositionTask){
            event = BuiltinAnimationEvent.PHASE_POS_END;
        }

        if(event != null && id != null)
            this.player.player().eventManager().callEvent(event, id, new AnimationEventContext(this.player.player(), this.holder, this.centerSupplier.get(), hook));
    }

    @Override
    public void run() {

        if(currentTask == null || currentTask.isFinished()) {

            if(currentTask != null)
                onEnd(currentTask);

            A phase = animations.get(index);
            currentTask = createTask(holder, phase);

            if(currentTask != null)
                onStart(currentTask);

            index++;
            if(index >= animations.size())
                index = 0;

        } else {
            currentTask.run();
            onPlay(currentTask);
        }

    }

}
