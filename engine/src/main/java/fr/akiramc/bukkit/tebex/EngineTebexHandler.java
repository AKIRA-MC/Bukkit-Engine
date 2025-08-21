package fr.akiramc.bukkit.tebex;

import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.module.tebex.TebexModule;
import com.lunarclient.apollo.module.tebex.TebexEmbeddedCheckoutSupport;
import com.lunarclient.apollo.player.ApolloPlayer;
import fr.akiramc.bukkit.tebex.basket.BasketManager;
import fr.akiramc.bukkit.tebex.model.Basket;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.bukkit.util.nms.Title;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EngineTebexHandler implements TebexHandler {
    private static final Logger LOGGER = Logger.getLogger(EngineTebexHandler.class.getName());
    
    private EngineTebexAPI tebexAPI;

    public EngineTebexHandler(String webstoreToken, TebexConfig config) {
        // Activer le debug pour voir les erreurs
        config.setDebug(true);
        
        this.tebexAPI = new EngineTebexAPI();
        this.tebexAPI.initialize(webstoreToken, config);
        
        this.tebexAPI.validateConnection().thenAccept(success -> {
            if (success) {
                LOGGER.info("Tebex API connection validated successfully");
            } else {
                LOGGER.severe("Failed to validate Tebex API connection");
            }
        }).exceptionally(throwable -> {
            LOGGER.log(Level.SEVERE, "Error validating Tebex connection", throwable);
            return null;
        });
    }
    
    @Override
    public TebexAPI getAPI() {
        return tebexAPI;
    }
    
    @Override
    public CompletableFuture<String> createPlayerBasket(Player player) {
        return createPlayerBasket(player, null, null);
    }
    
    @Override
    public CompletableFuture<String> createPlayerBasket(Player player, String completeUrl, String cancelUrl) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return CompletableFuture.failedFuture(new IllegalStateException("Profile not found for player " + player.getName()));
        }

        BasketManager.BasketCreateRequest request = new BasketManager.BasketCreateRequest()
                .setUsername(profile.getName())
                .setUsernameId(player.getUniqueId().toString())
                .setIpAddress(player.getAddress() != null ? player.getAddress().getAddress().getHostAddress() : null);
        
        if (completeUrl != null) {
            request.setCompleteUrl(completeUrl);
        }
        if (cancelUrl != null) {
            request.setCancelUrl(cancelUrl);
        }

        player.closeInventory();
        Title.sendTitle(player, 10, 100, 10, "", "§2» §aLoading basket... §2«");
        return tebexAPI.getBasketManager().createBasket(request)
                .thenApply(Basket::getIdent)
                .exceptionally(throwable -> {
                    LOGGER.log(Level.SEVERE, "Failed to create basket for player " + player.getName(), throwable);
                    player.sendMessage(CC.prefix(CC.translateOrDefault(player, "tebex_basket_creation_failed", 
                            "§cImpossible de créer le panier. Veuillez réessayer."), CC.AKIRA_PREFIX));
                    return null;
                });
    }
    
    @Override
    public CompletableFuture<Boolean> openCheckout(Player player, String basketIdent) {
        if (tryOpenApolloCheckout(player, basketIdent)) {
            System.out.println("Basket indent is " + basketIdent);
            sendCheckoutMessageWithApollo(player, "https://checkout.tebex.io/checkout/" + basketIdent);
        }
        
        // Non-Lunar Client user or Apollo not supported, use web checkout
        return tebexAPI.getBasketManager().getBasket(basketIdent)
                .thenApply(basket -> {
                    String checkoutUrl = tebexAPI.getBasketManager().getCheckoutUrl(basket);
                    
                    if (checkoutUrl != null) {
                        sendCheckoutMessage(player, checkoutUrl);
                        return true;
                    } else {
                        return false;
                    }
                })
                .exceptionally(throwable -> {
                    LOGGER.log(Level.SEVERE, "Failed to open checkout for basket " + basketIdent, throwable);
                    return false;
                });
    }
    
    private boolean tryOpenApolloCheckout(Player player, String basketIdent) {
        try {
            Optional<ApolloPlayer> apolloPlayerOpt = Apollo.getPlayerManager().getPlayer(player.getUniqueId());
            
            if (apolloPlayerOpt.isEmpty()) {
                return false; // Not a Lunar Client user
            }
            
            ApolloPlayer apolloPlayer = apolloPlayerOpt.get();
            TebexEmbeddedCheckoutSupport checkoutSupport = apolloPlayer.getTebexEmbeddedCheckoutSupport();
            
            if (checkoutSupport == TebexEmbeddedCheckoutSupport.UNSUPPORTED) {
                return false; // Lunar Client doesn't support embedded checkout
            }
            
            // Get locale from player's profile
            String locale = "fr_FR"; // Default to French
            // You could get this from the player's profile if available

            TebexModule tebexModule = Apollo.getModuleManager().getModule(TebexModule.class);
            tebexModule.displayTebexEmbeddedCheckout(apolloPlayer, basketIdent, locale);
            
            LOGGER.info("Opened Apollo Tebex checkout for player " + player.getName());
            return true;
            
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to open Apollo Tebex checkout", e);
            return false;
        }
    }
    
    private void sendCheckoutMessageWithApollo(Player player, String checkoutUrl) {
        player.sendMessage();
        player.sendMessage(CC.translate(player, "tebex_checkout_new_header"));

        TextComponent text = new TextComponent(CC.translate(player, "tebex_checkout_new_link"));
        text.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, checkoutUrl));
        text.setHoverEvent(CC.hover(CC.translate(player, "tebex_checkout_new_click")));
        player.spigot().sendMessage(text);
        player.sendMessage();
    }
    
    private void sendCheckoutMessage(Player player, String checkoutUrl) {
        player.sendMessage();
        player.sendMessage(CC.translate(player, "tebex_checkout_new_header"));

        TextComponent text = new TextComponent(CC.translate(player, "tebex_checkout_new_link"));
        text.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, checkoutUrl));
        text.setHoverEvent(CC.hover(CC.translate(player, "tebex_checkout_new_click")));
        player.spigot().sendMessage(text);
        player.sendMessage();
    }
}