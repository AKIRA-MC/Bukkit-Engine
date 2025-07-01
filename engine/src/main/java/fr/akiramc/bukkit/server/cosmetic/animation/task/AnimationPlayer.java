package fr.akiramc.bukkit.server.cosmetic.animation.task;

import fr.akiramc.bukkit.server.cosmetic.animation.Animation;
import fr.akiramc.bukkit.server.cosmetic.animation.AnimationPackage;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEvent;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventManager;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationListener;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolderFactory;
import org.bukkit.Location;

import java.util.*;
import java.util.function.Supplier;

public class AnimationPlayer implements Runnable {

    public static final String MAIN_NAMESPACE = "main";

    private final Supplier<Location> center;
    private final AnimationHolderFactory holderFactory;

    private final AnimationEventManager eventManager;

    private final Map<String, Animation> animationRegistry = new HashMap<>();
    private final Map<String, SingleAnimationPlayer> animationPlayers = new HashMap<>();

    private final Collection<String> initialisedAnimations = new HashSet<>();

    private boolean running = true;
    private boolean started;

    public AnimationPlayer(Location center, AnimationHolderFactory holderFactory, AnimationPackage animations) {
        this(() -> center, holderFactory, animations);
    }

    public AnimationPlayer(Supplier<Location> centerProvider, AnimationHolderFactory holderFactory, AnimationPackage animations) {
        this.center = centerProvider;
        this.holderFactory = holderFactory;
        this.eventManager = new AnimationEventManager(this);
        for (Animation animation : animations.getAnimations())
            animationRegistry.put(animation.getId(), animation);

        for (String initAnimation : animations.getInitAnimations()){
            Animation animation = animationRegistry.get(initAnimation);
            if(animation == null)
                throw new IllegalArgumentException("Unknown animation id: " + initAnimation);

            addAnimation(initAnimation, null);
        }

    }

    @Override
    public void run() {
        if(!running)
            return;

        for (SingleAnimationPlayer animationPlayer : animationPlayers.values())
            if(initialisedAnimations.add(animationPlayer.animation().getId()))
                eventManager.callEvent(AnimationEvent.INIT, animationPlayer.animation().getId(), new AnimationEventContext(this, animationPlayer.holder(), center.get(), animationPlayer.animation()));


        this.eventManager.run();
        for (SingleAnimationPlayer animationPlayer : animationPlayers.values())
            animationPlayer.run();
    }

    public AnimationEventManager eventManager() {
        return eventManager;
    }

    public void addAnimation(String animationId, String standId) {

        Animation animation = animationRegistry.get(animationId);
        if(animation == null)
            throw new IllegalArgumentException("Unknown animation id: " + animationId);

        this.initialisedAnimations.remove(animationId);

        SingleAnimationPlayer currentPlayer = standId != null ? animationPlayers.get(standId) : null;
        AnimationHolder stand = currentPlayer != null ? currentPlayer.holder() : null;

        animationPlayers.put(animationId, stand != null ? new SingleAnimationPlayer(this, stand, animation, this.center) : new SingleAnimationPlayer(this, holderFactory, animation, this.center));
        for (AnimationListener listener : animation.getListeners())
            eventManager.registerListener(animationId, listener);
    }

    public void removeAnimation(String animationId, boolean destroyStand) {

        this.initialisedAnimations.remove(animationId);

        SingleAnimationPlayer player = animationPlayers.remove(animationId);
        if(player != null){
            if(destroyStand)
                player.holder().remove();

            for (AnimationListener listener : player.animation().getListeners())
                eventManager.unregisterListener(animationId, listener);
        }

    }

    public void stop() {
        running = false;
    }

    public void start() {
        running = true;
        if(!started) {
            started = true;
            eventManager.startTimer(AnimationPlayer.MAIN_NAMESPACE, 1, -1, false);
        }
    }

    public Supplier<Location> center() {
        return center;
    }

    public Collection<AnimationEventContext> createContexts(){
        Collection<AnimationEventContext> contexts = new HashSet<>(animationPlayers.size());
        for (SingleAnimationPlayer animationPlayer : animationPlayers.values())
            contexts.add(new AnimationEventContext(this, animationPlayer.holder(), center.get(), animationPlayer.animation()));
        return contexts;
    }

}
