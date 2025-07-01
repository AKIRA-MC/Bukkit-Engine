package fr.akiramc.bukkit.server.cosmetic.animation.action;

import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;

import java.util.function.Consumer;

public abstract class AnimationAction {

    private AnimationActionType type;

    public AnimationAction() {
    }

    public AnimationAction(AnimationActionType actionType) {
        this.type = actionType;
    }

    public static AnimationAction of(Consumer<AnimationEventContext> consumer) {
        return new AnimationAction() {
            @Override
            public void apply(AnimationEventContext context) {
                consumer.accept(context);
            }
        };
    }

    public abstract void apply(AnimationEventContext context);

    public AnimationActionType getType() {
        return type;
    }

}
