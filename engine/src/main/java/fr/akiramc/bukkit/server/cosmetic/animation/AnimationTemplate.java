package fr.akiramc.bukkit.server.cosmetic.animation;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationListener;
import lombok.Getter;

import java.util.*;

public class AnimationTemplate {

    @Getter
    private final Map<String, String> init = new LinkedHashMap<>(); // AnimationId -> HolderId
    @Getter
    private final Collection<Animation> animations = new ArrayList<>();

    @Getter
    private final Collection<String> holders = new ArrayList<>();

    private final List<AnimationListener> listeners = new ArrayList<>();
    @Getter
    private final Collection<AnimationAction> actions = new ArrayList<>();

    public AnimationTemplate() {
    }

    public AnimationTemplate addInit(Animation animation, String holder) {
        return addInit(animation.getId(), holder);
    }

    public AnimationTemplate addInit(String animation, String holder) {
        init.put(animation, holder);
        return this;
    }

    public AnimationTemplate removeInit(Animation animation) {
        return removeInit(animation.getId());
    }

    public AnimationTemplate removeInit(String animation) {
        init.remove(animation);
        return this;
    }

    public AnimationTemplate addAnimation(Animation animation) {
        animations.add(animation);
        return this;
    }

    public AnimationTemplate removeAnimation(Animation animation) {
        animations.remove(animation);
        return this;
    }

    public AnimationTemplate addHolder(String id) {
        holders.add(id);
        return this;
    }

    public AnimationTemplate removeHolder(String id) {
        holders.remove(id);
        return this;
    }

    public AnimationTemplate addListener(AnimationListener listener){
        listeners.add(listener);
        return this;
    }

    public AnimationTemplate removeListener(AnimationListener listener){
        listeners.remove(listener);
        return this;
    }

    public Collection<AnimationListener> getListeners() {
        return listeners;
    }

    public AnimationTemplate addAction(AnimationAction action){
        return addAction(action, 1);
    }

    public AnimationTemplate addAction(AnimationAction action, int times){
        for (int i = 0; i < times; i++)
            actions.add(action);
        return this;
    }

    public AnimationTemplate removeAction(AnimationAction action){
        actions.remove(action);
        return this;
    }

}
