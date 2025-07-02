package fr.akiramc.bukkit.server.cosmetic.animation.event;

import fr.akiramc.bukkit.server.cosmetic.animation.AnimIdentifiable;
import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AnimationListener implements Cloneable, AnimIdentifiable {

    private String id; // If '*', the listener will listen to all events of the specified type
    @Getter
    private AnimationEvent event;
    @Getter
    private final List<String> actions = new ArrayList<>();

    public AnimationListener() {
    }

    public AnimationListener(AnimationEvent event, String id) {
        this.id = id;
        this.event = event;
    }

    @Override
    public AnimationListener clone() {
        return clone(id);
    }

    public AnimationListener clone(String id) {
        AnimationListener clone = new AnimationListener(event, id);
        clone.actions.addAll(actions);
        return clone;
    }

    @Override
    public String getId() {
        return id;
    }

    /* Todo: Handle static instructions
    public static AnimationListener of(AnimationEvent event, String id, AnimationAction... actions) {
        AnimationListener listener = new AnimationListener()
                .setEvent(event)
                .setId(id);
        for (AnimationAction action : actions)
            listener.addAction(action);
        return listener;
    }*/

    public AnimationListener setEvent(AnimationEvent event) {
        this.event = event;
        return this;
    }

    public AnimationListener setId(String id) {
        this.id = id;
        return this;
    }

    public boolean isListeningTo(String id){
        return this.id != null && (this.id.equals("*") || this.id.equalsIgnoreCase(id));
    }

    public AnimationListener addAction(AnimationAction action) {
        return addAction(action.getId());
    }

    public AnimationListener addAction(String action) {
        actions.add(action);
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AnimationListener that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return "AnimationListener{" +
                "id='" + id + '\'' +
                ", event=" + event +
                ", actions=" + actions +
                '}';
    }
    
}
