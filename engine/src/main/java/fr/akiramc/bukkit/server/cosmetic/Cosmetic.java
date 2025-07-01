package fr.akiramc.bukkit.server.cosmetic;

import fr.akiramc.bukkit.server.cosmetic.holder.CosmeticHolder;
import lombok.Getter;
import lombok.Setter;

public abstract class Cosmetic<C extends CosmeticConfig> {

    @Getter
    protected final CosmeticItem item;
    @Getter
    protected final CosmeticHolder owner;

    protected final C config;

    @Getter @Setter
    private boolean active;

    public Cosmetic(CosmeticItem item) {
        this(item, null);
    }

    public Cosmetic(CosmeticItem item, CosmeticHolder owner) {
        this.item = item;
        this.owner = owner;

        this.config = item.getConfig(configClass());
        this.active = owner != null;
    }

    protected abstract Class<C> configClass();
    protected abstract C createConfig();

    public abstract Cosmetic<C> copy(CosmeticHolder holder);

}
