package fr.akiramc.bukkit.server.cosmetic.animation;

import java.util.Collection;
import java.util.HashSet;

public class AnimationPackage {

    private final Collection<String> initAnimations = new HashSet<>();
    private final Collection<Animation> animations = new HashSet<>();

    public AnimationPackage() {
    }

    public Collection<String> getInitAnimations() {
        return initAnimations;
    }

    public AnimationPackage addInitAnimation(String id) {
        initAnimations.add(id);
        return this;
    }

    public AnimationPackage removeInitAnimation(String id) {
        initAnimations.remove(id);
        return this;
    }

    public AnimationPackage addAnimation(Animation animation) {
        animations.add(animation);
        return this;
    }

    public AnimationPackage removeAnimation(Animation animation) {
        animations.remove(animation);
        return this;
    }

    public Collection<Animation> getAnimations() {
        return animations;
    }

}
