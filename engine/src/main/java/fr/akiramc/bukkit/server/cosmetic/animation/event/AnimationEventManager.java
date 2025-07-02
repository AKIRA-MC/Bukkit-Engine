package fr.akiramc.bukkit.server.cosmetic.animation.event;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.action.types.StartTimerAnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.action.types.StopAllTimersAnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.action.types.StopTimerAnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.task.AnimationPlayer;

import java.util.*;

public class AnimationEventManager implements Runnable {

    private final AnimationPlayer parent;
    private final Map<String, Map<String, AnimationTimer>> timers = new HashMap<>(); // AnimationId, TimerId
    private final Collection<AnimationListener> listeners;
    private final Map<String, AnimationAction> actions;

    public AnimationEventManager(AnimationPlayer player, Collection<AnimationListener> listeners, Map<String, AnimationAction> actions) {
        this.parent = player;
        this.listeners = listeners;
        this.actions = actions;
    }

    @Override
    public void run() {

        /*for (Map.Entry<String, AnimationTimer> entry : this.timers.entrySet()) {

            String id = entry.getKey();
            AnimationTimer timer = entry.getValue();

            if(timer.isFinished()){
                stopTimer(id, timer.callEndEvent());
                continue;
            }

            timer.run();
        }*/

        for (Map.Entry<String, Map<String, AnimationTimer>> mapEntry : this.timers.entrySet()) {

            String animationId = mapEntry.getKey();
            for (Map.Entry<String, AnimationTimer> timerEntry : mapEntry.getValue().entrySet()) {
                String id = timerEntry.getKey();
                AnimationTimer timer = timerEntry.getValue();

                if(timer.isFinished()){
                    stopTimer(animationId, id, timer.callEndEvent());
                    continue;
                }

                timer.run();
            }

        }

    }

    public void registerListeners(AnimationListener listener, AnimationListener... listeners){
        this.listeners.add(listener);
        Collections.addAll(this.listeners, listeners);
    }

    public void unregisterListener(AnimationListener listener, AnimationListener... listeners){
        this.listeners.remove(listener);
        for (AnimationListener l : listeners)
            this.listeners.remove(l);
    }

    public void callEvent(AnimationEvent event, String id, AnimationEventContext eventContext){

        if(eventContext == null)
            return;

        for (AnimationListener listener : this.listeners) {
            if(!sameEvent(listener.getEvent(), event))
                continue;

            if(!listener.isListeningTo(id))
                continue;

            applyActions(eventContext, listener.getActions());
        }

    }

    public void callIndependentEvent(AnimationEvent event){ //, String id

        Collection<AnimationEventContext> contexts = this.parent.createContexts();
        //Collection<AnimationEventContext> contexts = Set.of(this.parent.createContext());
        for (AnimationEventContext context : contexts) {

            for (AnimationListener listener : this.listeners) {

                for (String animation : parent.getRunning()) {

                    if(context.hook() != null && !context.hook().getId().equals(animation))
                        continue;

                    if(!sameEvent(listener.getEvent(), event))
                        continue;

                    if(!listener.isListeningTo(animation)) // Was id here
                        continue;

                    applyActions(context, listener.getActions());

                }

            }

        }

    }

    private void applyActions(AnimationEventContext context, Collection<String> actionIds) {
        for (String actionId : actionIds) {
            AnimationAction action = this.actions.get(actionId);
            if(action == null)
                throw new IllegalArgumentException("Unknown action id: " + actionId);
            action.apply(context);
        }
    }

    public void startTimer(StartTimerAnimationAction action){ //String id, int delay, int max, boolean callEvent, boolean callEndEvent
        String animation = action.getBinding();
        if(animation == null)
            throw new IllegalArgumentException("Cannot start timer without being bound to an animation");

        String id = action.getTimer();
        Map<String, AnimationTimer> timers = this.timers.computeIfAbsent(animation, k -> new HashMap<>());
        timers.put(id, new AnimationTimer(this, parent, id, animation, action.doFireEndEvent(), action.getDelay(), action.getRepeat()));
        if(action.doFireEvent()) {
            callEvent(BuiltinAnimationEvent.TIMER_START, id, this.parent.createContext(animation));
            //callIndependentEvent(AnimationEvent.TIMER_START, id);
        }
    }

    public void stopTimer(StopTimerAnimationAction action){
        stopTimer(action.getBinding(), action.getTimer(), action.doFireEvent());
    }

    public void stopTimer(String animation, String id, boolean callEvent){
        /*if(AnimationPlayer.MAIN_NAMESPACE.equalsIgnoreCase(id))
            throw new IllegalArgumentException("Cannot stop main timer");*/

        Map<String, AnimationTimer> timers = this.timers.get(animation);
        if(timers == null)
            return;

        AnimationTimer timer = timers.remove(id);
        if(timer != null && callEvent) {
            //callIndependentEvent(AnimationEvent.TIMER_END, id);
            callEvent(BuiltinAnimationEvent.TIMER_END, id, this.parent.createContext(animation));
        }
    }

    public void stopAll(StopAllTimersAnimationAction action) {
        stopAll(action.getBinding(), action.doFireEvent());
    }

    public void stopAll(String animation, boolean callEvent){

        Map<String, AnimationTimer> timers = this.timers.remove(animation);
        if(timers == null)
            return;

        for (String id : new HashSet<>(timers.keySet())){

            AnimationTimer timer = timers.remove(id);
            if(timer == null)
                continue;

            if(callEvent) {
                callEvent(BuiltinAnimationEvent.TIMER_END, id, this.parent.createContext(animation));
                //callIndependentEvent(AnimationEvent.TIMER_END, id);
            }
        }
    }

    private static boolean sameEvent(AnimationEvent event, AnimationEvent other){
        return event != null && other != null && event.getId() != null && event.getId().equalsIgnoreCase(other.getId());
    }

}
