package fr.akiramc.bukkit.server.cosmetic.animation.event;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.task.AnimationPlayer;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class AnimationEventManager implements Runnable {

    private final AnimationPlayer player;
    private final Map<String, AnimationTimer> timers = new ConcurrentHashMap<>();
    private final Multimap<String, AnimationListener> listeners = HashMultimap.create(); // AnimationId -> Listeners

    public AnimationEventManager(AnimationPlayer player) {
        this.player = player;
    }

    @Override
    public void run() {

        for (Map.Entry<String, AnimationTimer> entry : this.timers.entrySet()) {

            String id = entry.getKey();
            AnimationTimer timer = entry.getValue();

            if(timer.isFinished()){
                stopTimer(id, true);
                continue;
            }

            timer.run();
        }

    }

    public void registerListener(String animationId, AnimationListener... listeners){
        for (AnimationListener listener : listeners)
            this.listeners.put(animationId, listener);
    }

    public void unregisterListener(String animationId, AnimationListener... listeners){
        for (AnimationListener listener : listeners)
            this.listeners.remove(animationId, listener);
    }

    public void callEvent(AnimationEvent event, String id, AnimationEventContext eventContext){
        /*
        if(event.isAnimationDependant() && (eventContext == null || eventContext.stand() == null || eventContext.hook() == null))
            throw new IllegalArgumentException("Event " + event + " is animation dependant and requires a context");
        */

        for (AnimationListener listener : this.listeners.values()) {
            if(listener.getEvent() != event)
                continue;

            if(!listener.isListeningTo(id))
                continue;

            for (AnimationAction action : listener.getActions())
                action.apply(eventContext);

        }

    }

    public void callIndependentEvent(AnimationEvent event, String id){
        /*AnimationEventContext context = new AnimationEventContext(this.player, null, this.player.center().get(), null);
        callEvent(event, id, context);*/
        /*Collection<AnimationEventContext> contexts = this.player.createContexts();
        for (AnimationEventContext context : contexts)
            callEvent(event, id, context);*/

        Collection<AnimationEventContext> contexts = this.player.createContexts();
        for (AnimationEventContext context : contexts) {

            for (Map.Entry<String, AnimationListener> entry : new HashSet<>(this.listeners.entries())) {

                String animationIdOwner = entry.getKey();
                AnimationListener listener = entry.getValue();

                if(context.hook() != null && !context.hook().getId().equals(animationIdOwner))
                    continue;

                if(listener.getEvent() != event)
                    continue;

                if(!listener.isListeningTo(id))
                    continue;

                for (AnimationAction action : listener.getActions())
                    action.apply(context);
            }

        }

    }

    public void startTimer(String id, int delay, int max, boolean callEvent){
        this.timers.put(id, new AnimationTimer(id, delay, max));
        if(callEvent)
            callIndependentEvent(AnimationEvent.TIMER_START, id);
    }

    public void stopTimer(String id, boolean callEvent){
        if(AnimationPlayer.MAIN_NAMESPACE.equalsIgnoreCase(id))
            throw new IllegalArgumentException("Cannot stop main timer");

        AnimationTimer timer = this.timers.remove(id);
        if(timer != null && callEvent)
            callIndependentEvent(AnimationEvent.TIMER_END, id);
    }

    public void stopAll(boolean callEvent){
        for (String id : new HashSet<>(this.timers.keySet())){
            AnimationTimer timer = this.timers.remove(id);
            if(timer == null) continue;
            if(callEvent)
                callIndependentEvent(AnimationEvent.TIMER_END, id);
        }
    }

    private class AnimationTimer implements Runnable {

        private final String id;
        private final int delay;
        private final int max;
        private int ticks;

        public AnimationTimer(String id, int delay, int max) {
            this.id = id;
            this.delay = Math.max(1, delay);
            this.max = max;
        }

        @Override
        public void run() {
            this.ticks++;
            if(this.ticks % this.delay == 0)
                callIndependentEvent(AnimationEvent.TIMER_PLAY, id);
        }

        private boolean isFinished(){
            return this.max > 0 && this.ticks >= this.max;
        }

    }

}
