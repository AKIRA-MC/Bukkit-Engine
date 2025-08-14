package fr.akiramc.bukkit.server.cosmetic.animation.event;

import fr.akiramc.bukkit.server.cosmetic.animation.AnimIdentifiable;
import fr.akiramc.bukkit.server.cosmetic.animation.task.AnimationPlayer;

class AnimationTimer implements Runnable, AnimIdentifiable {

    private final String id;
    private final String animation;
    private final boolean endEvent;
    private final int delay;

    private int repeat;
    private final boolean infinite;

    private int ticks;

    private final AnimationPlayer parent;
    private final AnimationEventManager eventManager;

    public AnimationTimer(AnimationEventManager eventManager, AnimationPlayer parent, String id, String animation, boolean endEvent, int delay, int repeat) {
        this.animation = animation;
        this.id = id;
        this.endEvent = endEvent;
        this.delay = Math.max(1, delay);
        this.repeat = repeat;
        this.infinite = repeat == -1;
        this.eventManager = eventManager;
        this.parent = parent;
    }

    @Override
    public void run() {
        this.ticks++;
        if(this.ticks % this.delay == 0) {
            if(!this.infinite)
                this.repeat--;
            //this.eventManager.callEvent(AnimationEvent.TIMER_PLAY, id);
            this.eventManager.callEvent(BuiltinAnimationEvent.TIMER_PLAY, this.id, this.parent.createContext(this.animation));
        }
    }

    @Override
    public String getId() {
        return id;
    }

    public boolean isFinished(){
        return !this.infinite && this.repeat <= 0;
    }

    public boolean callEndEvent(){
        return this.endEvent;
    }

}