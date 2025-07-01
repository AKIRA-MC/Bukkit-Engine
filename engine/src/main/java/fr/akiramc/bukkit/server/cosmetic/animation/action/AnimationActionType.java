package fr.akiramc.bukkit.server.cosmetic.animation.action;

import fr.akiramc.bukkit.server.cosmetic.animation.action.types.*;

public enum AnimationActionType {

    START_ANIMATION(StartAnimationAction.class),
    STOP_ANIMATION(StopAnimationAction.class),

    CHANGE_EQUIPMENT(ChangeStatusAction.class),
    CHANGE_STATUS(ChangeStatusAction.class),

    TELEPORT(TeleportAction.class),

    PLAY_PARTICLE(PlayParticleAction.class),
    PLAY_SOUND(PlaySoundAction.class),

    START_TIMER(StartTimerAction.class),
    STOP_TIMER(StopTimerAction.class),
    STOP_ALL_TIMERS(StopAllTimersAction.class)

    ;

    private final Class<? extends AnimationAction> clazz;

    AnimationActionType(Class<? extends AnimationAction> clazz) {
        this.clazz = clazz;
    }

    public Class<? extends AnimationAction> getClazz() {
        return clazz;
    }

}
