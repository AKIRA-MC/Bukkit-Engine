package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.event.AnimationEventContext;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.bukkit.configuration.ConfigurationSection;

@Accessors(chain = true)
public class StartAnimAnimationAction extends HolderAnimationAction {

    public static final String TYPE = "start_animation";

    @Getter @Setter
    private String holder;

    public StartAnimAnimationAction() {
    }

    public StartAnimAnimationAction(String id, String animation) {
        super(id, animation);
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        super.saveToYml(section);
        section.set("holder", holder);
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        super.loadFromYml(section);
        this.holder = section.getString("holder");
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public void apply(AnimationEventContext context) {
        context.player().startAnimation(holder, animation);
    }

    @Override
    public StartAnimAnimationAction setId(String id) {
        return (StartAnimAnimationAction) super.setId(id);
    }

    @Override
    public StartAnimAnimationAction setAnimation(String animation) {
        return (StartAnimAnimationAction) super.setAnimation(animation);
    }

    @Override
    public String toString() {
        return "StartAnimAnimationAction{" +
                "holder='" + holder + '\'' +
                ", animation='" + animation + '\'' +
                '}';
    }

}
