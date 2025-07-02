package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Accessors(chain = true)
public class StopAllTimersAnimationAction extends AnimationAction {

    public static final String TYPE = "stop_all_timers";

    @Getter @Setter
    private String binding;

    @Setter
    private boolean fireEvent = true;

    public StopAllTimersAnimationAction() {
    }

    public StopAllTimersAnimationAction(String id, String binding) {
        super(id);
        this.binding = binding;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void apply(AnimationEventContext context) {
        //context.player().eventManager().stopAll(binding, fireEvent);
        context.player().eventManager().stopAll(this);
    }

    @Override
    public StopAllTimersAnimationAction setId(String id) {
        return (StopAllTimersAnimationAction) super.setId(id);
    }

    public boolean doFireEvent() {
        return fireEvent;
    }

    @Override
    public String toString() {
        return "StopAllTimersAnimationAction{" +
                "binding='" + binding + '\'' +
                ", fireEvent=" + fireEvent +
                '}';
    }

}
