package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import org.bukkit.configuration.ConfigurationSection;

public class StopTimerAnimationAction extends TimerAnimationAction {

    public static final String TYPE = "stop_timer";

    public StopTimerAnimationAction() {
    }

    public StopTimerAnimationAction(String id, String timer, String binding) {
        super(id, timer, binding);
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void apply(AnimationEventContext context) {
        //context.player().eventManager().stopTimer(this.timer, this.fireEvent);
        context.player().eventManager().stopTimer(this);
    }

    @Override
    public StopTimerAnimationAction setId(String id) {
        return (StopTimerAnimationAction) super.setId(id);
    }

    @Override
    public StopTimerAnimationAction setBinding(String binding) {
        return (StopTimerAnimationAction) super.setBinding(binding);
    }

    @Override
    public StopTimerAnimationAction setFireEvent(boolean fireEvent) {
        return (StopTimerAnimationAction) super.setFireEvent(fireEvent);
    }

    @Override
    public String toString() {
        return "StopTimerAnimationAction{" +
                "timer='" + timer + '\'' +
                ", binding='" + binding + '\'' +
                ", fireEvent=" + fireEvent +
                '}';
    }

}
