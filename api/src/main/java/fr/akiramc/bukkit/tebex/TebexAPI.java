package fr.akiramc.bukkit.tebex;

import fr.akiramc.bukkit.tebex.basket.BasketManager;
import fr.akiramc.bukkit.tebex.store.StoreManager;
import fr.akiramc.bukkit.tebex.auth.AuthManager;
import fr.akiramc.bukkit.tebex.discount.DiscountManager;

import java.util.concurrent.CompletableFuture;

public interface TebexAPI {
    
    void initialize(String webstoreToken);
    
    void initialize(String webstoreToken, TebexConfig config);
    
    BasketManager getBasketManager();
    
    StoreManager getStoreManager();
    
    AuthManager getAuthManager();
    
    DiscountManager getDiscountManager();
    
    String getWebstoreToken();
    
    TebexConfig getConfig();
    
    CompletableFuture<Boolean> validateConnection();
    
    void shutdown();
}