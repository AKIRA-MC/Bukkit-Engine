package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.bukkit.configuration.ConfigurationSection;

@Setter
@Accessors(chain = true)
public abstract class TimerAnimationAction extends AnimationAction {

    @Getter
    protected String timer;
    @Getter
    protected String binding;
    protected boolean fireEvent = true;

    public TimerAnimationAction() {
    }

    protected TimerAnimationAction(String id, String timer, String binding) {
        super(id);
        this.timer = timer;
        this.binding = binding;
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        super.loadFromYml(section);

        this.timer = section.getString("timer");
        this.binding = section.getString("binding");
        this.fireEvent = section.getBoolean("fire-event", true);
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        super.saveToYml(section);

        section.set("timer", timer);
        section.set("binding", binding);
        section.set("fire-event", fireEvent);
    }

    @Override
    public TimerAnimationAction setId(String id) {
        return (TimerAnimationAction) super.setId(id);
    }

    public boolean doFireEvent() {
        return fireEvent;
    }

}
