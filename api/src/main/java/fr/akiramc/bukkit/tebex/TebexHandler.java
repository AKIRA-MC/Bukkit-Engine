package fr.akiramc.bukkit.tebex;

import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;

public interface TebexHandler {
    TebexAPI getAPI();
    
    CompletableFuture<String> createPlayerBasket(Player player);
    
    CompletableFuture<String> createPlayerBasket(Player player, String completeUrl, String cancelUrl);
    
    CompletableFuture<Boolean> openCheckout(Player player, String basketIdent);
}