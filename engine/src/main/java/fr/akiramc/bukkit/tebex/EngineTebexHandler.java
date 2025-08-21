package fr.akiramc.bukkit.tebex;

import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.module.tebex.TebexModule;
import com.lunarclient.apollo.module.tebex.TebexEmbeddedCheckoutSupport;
import com.lunarclient.apollo.player.ApolloPlayer;
import fr.akiramc.bukkit.tebex.basket.BasketManager;
import fr.akiramc.bukkit.tebex.model.Basket;
import fr.akiramc.bukkit.util.chat.CC;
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
        BasketManager.BasketCreateRequest request = new BasketManager.BasketCreateRequest()
                .setUsername(player.getName())
                .setUsernameId(player.getUniqueId().toString())
                .setIpAddress(player.getAddress() != null ? player.getAddress().getAddress().getHostAddress() : null);
        
        if (completeUrl != null) {
            request.setCompleteUrl(completeUrl);
        }
        if (cancelUrl != null) {
            request.setCancelUrl(cancelUrl);
        }
        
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
            // Apollo checkout was opened successfully, but still fetch URL for fallback message
            return tebexAPI.getBasketManager().getBasket(basketIdent)
                    .thenApply(basket -> {
                        String checkoutUrl = tebexAPI.getBasketManager().getCheckoutUrl(basket);
                        if (checkoutUrl != null) {
                            sendCheckoutMessageWithApollo(player, checkoutUrl);
                        }
                        return true;
                    })
                    .exceptionally(throwable -> {
                        LOGGER.log(Level.WARNING, "Failed to get checkout URL for Apollo user", throwable);
                        return true; // Apollo checkout was already opened
                    });
        }
        
        // Non-Lunar Client user or Apollo not supported, use web checkout
        return tebexAPI.getBasketManager().getBasket(basketIdent)
                .thenApply(basket -> {
                    String checkoutUrl = tebexAPI.getBasketManager().getCheckoutUrl(basket);
                    
                    if (checkoutUrl != null) {
                        sendCheckoutMessage(player, checkoutUrl);
                        return true;
                    } else {
                        player.sendMessage(CC.prefix(CC.translateOrDefault(player, "tebex_checkout_url_failed", 
                                "§cImpossible de générer le lien de paiement."), CC.AKIRA_PREFIX));
                        return false;
                    }
                })
                .exceptionally(throwable -> {
                    LOGGER.log(Level.SEVERE, "Failed to open checkout for basket " + basketIdent, throwable);
                    player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "tebex_checkout_open_failed", 
                            "§cImpossible d'ouvrir la page de paiement. Veuillez réessayer."));
                    return false;
                });
    }
    
    private boolean tryOpenApolloCheckout(Player player, String basketIdent) {
        try {
            Optional<ApolloPlayer> apolloPlayerOpt = Apollo.getPlayerManager().getPlayer(player.getUniqueId());
            
            if (!apolloPlayerOpt.isPresent()) {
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
        String border = CC.translateOrDefault(player, "tebex_checkout_border", 
                "§8━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        
        player.sendMessage("");
        player.sendMessage(border);
        player.sendMessage(CC.translateOrDefault(player, "tebex_checkout_header", " §8» §6§lBOUTIQUE"));
        player.sendMessage("");
        player.sendMessage(CC.translateOrDefault(player, "tebex_apollo_opened", 
                " §a✓ §fLa boutique s'est ouverte dans Lunar Client!"));
        player.sendMessage("");
        player.sendMessage(CC.translateOrDefault(player, "tebex_apollo_fallback", 
                " §7Si la fenêtre ne s'ouvre pas, utilise ce lien:"));
        player.sendMessage(CC.translateOrDefault(player, "tebex_checkout_copy_link_short", 
                " §f{0}", checkoutUrl));
        player.sendMessage("");
        player.sendMessage(border);
        player.sendMessage("");
    }
    
    private void sendCheckoutMessage(Player player, String checkoutUrl) {
        String border = CC.translateOrDefault(player, "tebex_checkout_border", 
                "§8━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        
        player.sendMessage("");
        player.sendMessage(border);
        player.sendMessage(CC.translateOrDefault(player, "tebex_checkout_header", " §8» §6§lBOUTIQUE"));
        player.sendMessage("");
        player.sendMessage(CC.translateOrDefault(player, "tebex_checkout_instruction", 
                " §fClique sur le lien ci-dessous pour finaliser ton achat:"));
        player.sendMessage("");
        
        String linkText = CC.translateOrDefault(player, "tebex_checkout_link_text", 
                " §e§l[CLIQUER ICI] §7pour ouvrir la boutique");
        String linkHover = CC.translateOrDefault(player, "tebex_checkout_link_hover", 
                "§6§l» §eClique pour accéder à la page de paiement");
        
        TextComponent linkComponent = new TextComponent(linkText);
        linkComponent.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, checkoutUrl));
        linkComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, 
                new ComponentBuilder(linkHover).create()));
        
        player.spigot().sendMessage(linkComponent);
        
        player.sendMessage("");
        player.sendMessage(CC.translateOrDefault(player, "tebex_checkout_copy_link", 
                " §7Ou copie ce lien: §f{0}", checkoutUrl));
        player.sendMessage("");
        player.sendMessage(border);
        player.sendMessage("");
    }
}