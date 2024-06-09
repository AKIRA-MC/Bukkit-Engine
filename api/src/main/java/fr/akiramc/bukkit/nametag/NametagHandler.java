package fr.akiramc.bukkit.nametag;

/**
 * The nametag handler is used to register nametag adapters.
 */
public interface NametagHandler {
    /**
     * Register a nametag adapter.
     * This will override the previous adapter if it was already registered.
     *
     * @param adapter The adapter to register.
     */
    void registerAdapter(NametagAdapter adapter);
}
