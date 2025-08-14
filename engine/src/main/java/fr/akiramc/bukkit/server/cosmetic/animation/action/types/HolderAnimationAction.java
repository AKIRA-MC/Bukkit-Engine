package fr.akiramc.bukkit.server.cosmetic.animation.action.types;

import fr.akiramc.bukkit.server.cosmetic.animation.action.AnimationAction;
import org.bukkit.configuration.ConfigurationSection;

public abstract class HolderAnimationAction extends AnimationAction {

    protected String animation;

    public HolderAnimationAction() {
    }

    public HolderAnimationAction(String id, String animation) {
        super(id);
        this.animation = animation;
    }

    @Override
    public void saveToYml(ConfigurationSection section) {
        super.saveToYml(section);
        section.set("animation", animation);
    }

    @Override
    public void loadFromYml(ConfigurationSection section) {
        super.loadFromYml(section);
        this.animation = section.getString("animation");
    }

    @Override
    public HolderAnimationAction setId(String id) {
        return (HolderAnimationAction) super.setId(id);
    }

    public String getAnimation() {
        return animation;
    }

    public HolderAnimationAction setAnimation(String animation) {
        this.animation = animation;
        return this;
    }

}
