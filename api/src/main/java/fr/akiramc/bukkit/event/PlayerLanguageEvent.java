package fr.akiramc.bukkit.event;

import fr.akiramc.shared.i18n.TranslationLang;
import fr.akiramc.shared.profile.Profile;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.event.server.ServerEvent;

/**
 * Represents a server tick event.
 */
public class PlayerLanguageEvent extends PlayerEvent {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Profile profile;
    private final TranslationLang newLanguage;

    public PlayerLanguageEvent(Player player, Profile profile, TranslationLang newLanguage) {
        super(player);
        this.profile = profile;
        this.newLanguage = newLanguage;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public Profile getProfile() {
        return profile;
    }

    public TranslationLang getNewLanguage() {
        return newLanguage;
    }
}
