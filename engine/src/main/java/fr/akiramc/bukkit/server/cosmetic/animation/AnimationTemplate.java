package fr.akiramc.bukkit.server.cosmetic.animation;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.action.types.*;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationListener;
import fr.akiramc.bukkit.util.YmlSerializable;
import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;

import java.util.*;
import java.util.function.Supplier;

public class AnimationTemplate implements YmlSerializable {

    private static final Map<String, Supplier<? extends AnimationAction>> ACTION_REGISTRY = new HashMap<>();
    private static final Map<Class<? extends AnimationAction>, String> ACTION_TYPE_REGISTRY = new HashMap<>();

    static {

        ACTION_REGISTRY.put(StartAnimAnimationAction.TYPE, StartAnimAnimationAction::new);
        ACTION_TYPE_REGISTRY.put(StartAnimAnimationAction.class, StartAnimAnimationAction.TYPE);

        ACTION_REGISTRY.put(StopAnimAnimationAction.TYPE, StopAnimAnimationAction::new);
        ACTION_TYPE_REGISTRY.put(StopAnimAnimationAction.class, StopAnimAnimationAction.TYPE);

        ACTION_REGISTRY.put(EquipmentAnimationAction.TYPE, EquipmentAnimationAction::new);
        ACTION_TYPE_REGISTRY.put(EquipmentAnimationAction.class, EquipmentAnimationAction.TYPE);
        ACTION_REGISTRY.put(StatusAnimationAction.TYPE, StatusAnimationAction::new);
        ACTION_TYPE_REGISTRY.put(StatusAnimationAction.class, StatusAnimationAction.TYPE);

        ACTION_REGISTRY.put(TeleportAnimationAction.TYPE, TeleportAnimationAction::new);
        ACTION_TYPE_REGISTRY.put(TeleportAnimationAction.class, TeleportAnimationAction.TYPE);

        ACTION_REGISTRY.put(ParticleAnimationAction.TYPE, ParticleAnimationAction::new);
        ACTION_TYPE_REGISTRY.put(ParticleAnimationAction.class, ParticleAnimationAction.TYPE);

        ACTION_REGISTRY.put(SoundAnimationAction.TYPE, SoundAnimationAction::new);
        ACTION_TYPE_REGISTRY.put(SoundAnimationAction.class, SoundAnimationAction.TYPE);

        ACTION_REGISTRY.put(StartTimerAnimationAction.TYPE, StartTimerAnimationAction::new);
        ACTION_TYPE_REGISTRY.put(StartTimerAnimationAction.class, StartTimerAnimationAction.TYPE);
        ACTION_REGISTRY.put(StopTimerAnimationAction.TYPE, StopTimerAnimationAction::new);
        ACTION_TYPE_REGISTRY.put(StopTimerAnimationAction.class, StopTimerAnimationAction.TYPE);
        ACTION_REGISTRY.put(StopAllTimersAnimationAction.TYPE, StopAllTimersAnimationAction::new);
        ACTION_TYPE_REGISTRY.put(StopAllTimersAnimationAction.class, StopAllTimersAnimationAction.TYPE);

    }

    @Getter
    private final Map<String, String> init = new LinkedHashMap<>(); // AnimationId -> HolderId
    @Getter
    private final Collection<Animation> animations = new ArrayList<>();

    @Getter
    private final Collection<String> holders = new ArrayList<>();

    private final List<AnimationListener> listeners = new ArrayList<>();
    @Getter
    private final List<AnimationAction> actions = new ArrayList<>();

    private transient final Map<String, Supplier<? extends AnimationAction>> actionRegistry = new HashMap<>(ACTION_REGISTRY);

    public AnimationTemplate() {
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {

        this.init.clear();

        ConfigurationSection initSection = section.getConfigurationSection("init");
        if (initSection != null) {
            for (String key : initSection.getKeys(false)) {
                String holder = initSection.getString(key);
                if (holder != null) {
                    this.init.put(key, holder);
                    this.holders.add(holder);
                }
            }
        }

        this.animations.clear();
        ConfigurationSection animationsSection = section.getConfigurationSection("animations");
        if (animationsSection != null) {
            for (String key : animationsSection.getKeys(false)) {
                Animation animation = new Animation();
                animation.loadFromYml(animationsSection.getConfigurationSection(key));
                this.animations.add(animation);
            }
        }

        this.holders.clear();
        this.holders.addAll(section.getStringList("holders"));

        this.listeners.clear();
        ConfigurationSection listenersSection = section.getConfigurationSection("listeners");
        if (listenersSection != null) {
            for (String key : listenersSection.getKeys(false)) {
                AnimationListener listener = new AnimationListener();
                listener.loadFromYml(listenersSection.getConfigurationSection(key));
                this.listeners.add(listener);
            }
        }

        this.actions.clear();
        ConfigurationSection actionsSection = section.getConfigurationSection("actions");
        if (actionsSection != null) {
            for (String key : actionsSection.getKeys(false)) {
                ConfigurationSection actionSection = actionsSection.getConfigurationSection(key);
                String type = actionSection.getString("type");
                Supplier<? extends AnimationAction> actionSupplier = actionRegistry.get(type);
                if (actionSupplier == null) {
                    throw new IllegalArgumentException("Unknown action type: " + type);
                }
                AnimationAction action = actionSupplier.get();
                action.loadFromYml(actionSection);
                this.actions.add(action);
            }
        }
    }

    @Override
    public void saveToYml(ConfigurationSection section) {

        section.set("holders", new ArrayList<>(holders));

        ConfigurationSection inits = section.createSection("init");
        for (Map.Entry<String, String> entry : this.init.entrySet())
            inits.set(entry.getKey(), entry.getValue());

        ConfigurationSection animationsSection = section.createSection("animations");
        for (Animation animation : this.animations) {
            ConfigurationSection animationSection = animationsSection.createSection(animation.getId());
            animation.saveToYml(animationSection);
        }

        ConfigurationSection actionsSection = section.createSection("actions");
        for (int i = 0; i < this.actions.size(); i++) {

            AnimationAction action = this.actions.get(i);
            ConfigurationSection actionSection = actionsSection.createSection(Integer.toString(i));
            actionSection.set("type", ACTION_TYPE_REGISTRY.getOrDefault(action.getClass(), action.getType()));
            action.saveToYml(actionSection);
        }

        ConfigurationSection listenersSection = section.createSection("listeners");
        for (int i = 0; i < this.listeners.size(); i++) {

            AnimationListener listener = this.listeners.get(i);
            ConfigurationSection listenerSection = listenersSection.createSection(Integer.toString(i));
            listener.saveToYml(listenerSection);

        }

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
