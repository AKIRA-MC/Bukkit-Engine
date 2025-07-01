package fr.akiramc.bukkit.server.cosmetic.animation.event;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AnimationListener {

    private AnimationEvent event;
    private String id; // If null or '*', the listener will listen to all events of the specified type
    private final List<AnimationAction> actions = new ArrayList<>();

    public AnimationListener() {
    }

    public static AnimationListener of(AnimationEvent event, String id, AnimationAction... actions) {
        AnimationListener listener = new AnimationListener()
                .setEvent(event)
                .setId(id);
        for (AnimationAction action : actions)
            listener.addAction(action);
        return listener;
    }

    public AnimationListener setEvent(AnimationEvent event) {
        this.event = event;
        return this;
    }

    public AnimationListener setId(String id) {
        this.id = id;
        return this;
    }

    public boolean isListeningTo(String id){
        return this.id == null || this.id.equals("*") || this.id.equalsIgnoreCase(id);
    }

    public AnimationListener addAction(AnimationAction action) {
        actions.add(action);
        return this;
    }

    public AnimationEvent getEvent() {
        return event;
    }

    public String getId() {
        return id;
    }

    public List<AnimationAction> getActions() {
        return Collections.unmodifiableList(actions);
    }

}
