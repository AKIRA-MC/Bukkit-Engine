package fr.akiramc.bukkit.server.cosmetic.animation.task;

import fr.akiramc.bukkit.server.cosmetic.animation.Animation;
import fr.akiramc.bukkit.server.cosmetic.animation.AnimationTemplate;
import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventManager;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationListener;
import fr.akiramc.bukkit.server.cosmetic.animation.event.BuiltinAnimationEvent;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolder;
import fr.akiramc.bukkit.server.cosmetic.animation.holder.AnimationHolderFactory;
import org.bukkit.Location;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

public class AnimationPlayer implements Runnable {

    //public static final String MAIN_NAMESPACE = "main";

    private final Supplier<Location> center;
    private final AnimationEventManager eventManager;

    private final Map<String, Animation> animations = new HashMap<>(); // AnimationId -> Animation
    private final Map<String, SingleAnimationPlayer> players = new HashMap<>(); // AnimationId -> SingleAnimationPlayer

    private final Collection<String> running = new HashSet<>(); // AnimationIds
    private final Map<String, AnimationHolder> holders = new HashMap<>(); // HolderId -> AnimationHolder

    private boolean playing = true;
    private boolean started;

    public AnimationPlayer(Location center, AnimationHolderFactory holderFactory, AnimationTemplate template) {
        this(center::clone, holderFactory, template);
    }

    public AnimationPlayer(Supplier<Location> centerProvider, AnimationHolderFactory holderFactory, AnimationTemplate template) {
        this.center = centerProvider;

        for (Animation animation : template.getAnimations())
            animations.put(animation.getId(), animation);

        for (String holderId : template.getHolders()) {

            Location location = center();
            AnimationHolder holder = holderFactory.createAnimationHolder(location);

            holder.setVisible(false);
            holders.put(holderId, holder);
        }

        List<AnimationListener> listeners = new CopyOnWriteArrayList<>(template.getListeners());
        Map<String, AnimationAction> actions = new HashMap<>();
        for (AnimationAction action : template.getActions())
            actions.put(action.getId(), action);

        this.eventManager = new AnimationEventManager(this, listeners, actions);

        for (Map.Entry<String, String> entry : template.getInit().entrySet()) {

            String initAnimation = entry.getKey();
            Animation animation = animations.get(initAnimation);
            if(animation == null)
                throw new IllegalArgumentException("Unknown init animation id: " + initAnimation);

            String holder = entry.getValue();
            startAnimation(initAnimation, holder);

        }

    }

    @Override
    public void run() {
        if(!playing)
            return;

        for (SingleAnimationPlayer player : players.values())
            if(running.add(player.animation().getId()))
                eventManager.callEvent(BuiltinAnimationEvent.ANIMATION_START, player.animation().getId(), new AnimationEventContext(this, player.holder(), player.center(), player.animation()));


        this.eventManager.run();
        for (SingleAnimationPlayer animationPlayer : players.values())
            animationPlayer.run();
    }

    public AnimationEventManager eventManager() {
        return eventManager;
    }

    public void startAnimation(String animationId, String holderId) {

        Animation animation = animations.get(animationId);
        if(animation == null)
            throw new IllegalArgumentException("Unknown animation id: " + animationId);

        this.running.remove(animationId);

        AnimationHolder holder = this.holders.get(holderId);
        if(holder == null)
            throw new IllegalArgumentException("Unknown holder id: " + holderId);

        final Location location = animation.getOffset().apply(center());
        holder.teleport(location);

        Supplier<Location> center = () -> {
            Location loc = center();
            loc = animation.getOffset().apply(loc);
            return loc;
        };

        players.put(animationId, new SingleAnimationPlayer(this, holder, animation, center)); // holder == null ?  : new SingleAnimationPlayer(this, holderFactory, animation, this.center)
        eventManager.callEvent(BuiltinAnimationEvent.ANIMATION_START, animationId, new AnimationEventContext(this, holder, center.get(), animation));
    }

    public void removeAnimation(String animationId, boolean destroyStand) {

        this.running.remove(animationId);

        SingleAnimationPlayer player = players.remove(animationId);
        if(player != null){
            eventManager.callEvent(BuiltinAnimationEvent.ANIMATION_END, animationId, new AnimationEventContext(this, player.holder(), player.center(), player.animation()));
            if(destroyStand) {
                player.holder().remove();
            }

            /*for (AnimationListener listener : player.animation().getListeners())
                eventManager.unregisterListener(animationId, listener);*/
        }

    }

    public void stop() {
        playing = false;
    }

    public void start() {
        playing = true;
        if(!started) {
            started = true;
            //eventManager.startTimer(AnimationPlayer.MAIN_NAMESPACE, 1, -1, false, false);
        }
    }

    public void destroy() {
        stop();
        for (SingleAnimationPlayer player : players.values())
            player.destroy();
        this.players.clear();

        for (AnimationHolder holder : holders.values())
            holder.remove();
        this.holders.clear();
    }

    public Location center() {
        return center.get().clone();
    }

    public boolean isPlaying() {
        return playing;
    }

    public Collection<String> getRunning() {
        return running;
    }

    public AnimationEventContext createContext(String animationId) {
        SingleAnimationPlayer player = players.get(animationId);
        if(player == null)
            return null;
        return new AnimationEventContext(this, player.holder(), player.center(), player.animation());
    }

    /**
     * Create a new context for independent events
     * @return the context
     */
    public AnimationEventContext createContext() {
        return new AnimationEventContext(this, null, center(), null);
    }

    public Collection<AnimationEventContext> createContexts(){
        Collection<AnimationEventContext> contexts = new HashSet<>(players.size());
        for (SingleAnimationPlayer animationPlayer : players.values())
            contexts.add(createContext(animationPlayer.animation().getId()));
        return contexts;
    }

}
