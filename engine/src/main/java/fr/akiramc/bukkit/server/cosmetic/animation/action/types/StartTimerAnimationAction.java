package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.bukkit.configuration.ConfigurationSection;

@Setter
@Accessors(chain = true)
public class StartTimerAnimationAction extends TimerAnimationAction {

    public static final String TYPE = "start_timer";

    private boolean fireEndEvent = true;

    @Getter
    private int repeat = -1;

    @Getter
    private int delay = 1;

    public StartTimerAnimationAction() {
    }

    public StartTimerAnimationAction(String id, String timer, String biding) {
        super(id, timer, biding);
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        super.loadFromYml(section);

        this.repeat = section.getInt("repeat", -1);
        this.delay = section.getInt("delay", 1);
        this.fireEndEvent = section.getBoolean("fire-end-event", true);
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        super.saveToYml(section);

        section.set("repeat", repeat);
        section.set("delay", delay);
        section.set("fire-end-event", fireEndEvent);
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void apply(AnimationEventContext context) {
        //context.player().eventManager().startTimer(this.timer, this.repeat, this.delay, this.fireEvent, this.fireEndEvent);
        context.player().eventManager().startTimer(this);
    }

    @Override
    public StartTimerAnimationAction setId(String id) {
        return (StartTimerAnimationAction) super.setId(id);
    }

    @Override
    public StartTimerAnimationAction setFireEvent(boolean fireEvent) {
        return (StartTimerAnimationAction) super.setFireEvent(fireEvent);
    }

    @Override
    public StartTimerAnimationAction setBinding(String binding) {
        return (StartTimerAnimationAction) super.setBinding(binding);
    }

    public boolean doFireEndEvent() {
        return fireEndEvent;
    }

    public StartTimerAnimationAction setFireEndEvent(boolean fireEndEvent) {
        this.fireEndEvent = fireEndEvent;
        return this;
    }

    public boolean doRepeatInfinitely() {
        return this.repeat == -1;
    }

    @Override
    public String toString() {
        return "StartTimerAnimationAction{" +
                "fireEndEvent=" + fireEndEvent +
                ", repeat=" + repeat +
                ", delay=" + delay +
                ", timer='" + timer + '\'' +
                ", binding='" + binding + '\'' +
                ", fireEvent=" + fireEvent +
                '}';
    }
}
