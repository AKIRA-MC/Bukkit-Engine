package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationActionType;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;

public class StartTimerAction extends TimerAction {

    private int repeat = -1;
    private int delay = 1;

    public StartTimerAction() {
        this(null);
    }

    public StartTimerAction(String id) {
        super(AnimationActionType.START_TIMER, id);
    }

    @Override
    public void apply(AnimationEventContext context) {
        context.player().eventManager().startTimer(this.id, this.repeat, this.delay, this.fireEvent);
    }

    @Override
    public StartTimerAction setId(String id) {
        return (StartTimerAction) super.setId(id);
    }

    @Override
    public StartTimerAction setFireEvent(boolean fireEvent) {
        return (StartTimerAction) super.setFireEvent(fireEvent);
    }

    public int getRepeat() {
        return repeat;
    }

    public int getDelay() {
        return delay;
    }

    public StartTimerAction setRepeat(int repeat) {
        this.repeat = repeat;
        return this;
    }

    public StartTimerAction setDelay(int delay) {
        this.delay = delay;
        return this;
    }

}
