package fr.akiramc.bukkit.server.cosmetic.animation.event;

public enum BuiltinAnimationEvent implements AnimationEvent {

    ANIMATION_START,
    ANIMATION_END,

    PHASE_PART_START,
    PHASE_PART_PLAY,
    PHASE_PART_END,

    PHASE_POS_START,
    PHASE_POS_PLAY,
    PHASE_POS_END,

    TIMER_START,
    TIMER_PLAY,
    TIMER_END,

    /* Custom events
    MOVE_START,
    MOVING,
    MOVE_END,


    IDLE_START,
    IDLING,
    IDLE_END,
    */

    ;

    BuiltinAnimationEvent() {
    }

    @Override
    public String getId() {
        return name();
    }

}
