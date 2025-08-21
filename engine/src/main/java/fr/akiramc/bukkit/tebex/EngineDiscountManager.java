package fr.akiramc.bukkit.tebex;

import com.google.gson.JsonObject;
import fr.akiramc.bukkit.tebex.client.TebexHttpClient;
import fr.akiramc.bukkit.tebex.discount.DiscountManager;
import fr.akiramc.bukkit.tebex.model.Basket;
import fr.akiramc.bukkit.tebex.model.Coupon;
import fr.akiramc.bukkit.tebex.model.GiftCard;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class EngineDiscountManager implements DiscountManager {
    
    private final TebexHttpClient httpClient;
    
    public EngineDiscountManager(TebexHttpClient httpClient) {
        this.httpClient = httpClient;
    }
    
    @Override
    public CompletableFuture<Basket> applyCoupon(String basketIdent, String couponCode) {
        JsonObject body = new JsonObject();
        body.addProperty("coupon_code", couponCode);
        
        return httpClient.post("/accounts/{token}/baskets/" + basketIdent + "/coupons", body, Basket.class);
    }
    
    @Override
    public CompletableFuture<Void> removeCoupon(String basketIdent, long couponId) {
        return httpClient.delete("/accounts/{token}/baskets/" + basketIdent + "/coupons/" + couponId);
    }
    
    @Override
    public CompletableFuture<List<Coupon>> getBasketCoupons(String basketIdent) {
        return httpClient.get("/baskets/" + basketIdent, Basket.class)
                .thenApply(basket -> basket.getCoupons());
    }
    
    @Override
    public CompletableFuture<Basket> applyGiftCard(String basketIdent, String cardCode) {
        JsonObject body = new JsonObject();
        body.addProperty("card_number", cardCode);
        
        return httpClient.post("/accounts/{token}/baskets/" + basketIdent + "/giftcards", body, Basket.class);
    }
    
    @Override
    public CompletableFuture<Void> removeGiftCard(String basketIdent, long cardId) {
        return httpClient.delete("/accounts/{token}/baskets/" + basketIdent + "/giftcards/" + cardId);
    }
    
    @Override
    public CompletableFuture<List<GiftCard>> getBasketGiftCards(String basketIdent) {
        return httpClient.get("/baskets/" + basketIdent, Basket.class)
                .thenApply(basket -> basket.getGiftCards());
    }
    
    @Override
    public CompletableFuture<Basket> applyCreatorCode(String basketIdent, String creatorCode) {
        JsonObject body = new JsonObject();
        body.addProperty("creator_code", creatorCode);
        
        return httpClient.post("/accounts/{token}/baskets/" + basketIdent + "/creator-codes", body, Basket.class);
    }
    
    @Override
    public CompletableFuture<Void> removeCreatorCode(String basketIdent) {
        return httpClient.delete("/accounts/{token}/baskets/" + basketIdent + "/creator-codes");
    }
    
    @Override
    public CompletableFuture<Boolean> validateCoupon(String couponCode) {
        JsonObject body = new JsonObject();
        body.addProperty("coupon_code", couponCode);
        
        return httpClient.post("/accounts/{token}/coupons/validate", body, JsonObject.class)
                .thenApply(response -> response.has("valid") && response.get("valid").getAsBoolean())
                .exceptionally(throwable -> false);
    }
    
    @Override
    public CompletableFuture<Boolean> validateGiftCard(String cardCode) {
        JsonObject body = new JsonObject();
        body.addProperty("card_number", cardCode);
        
        return httpClient.post("/accounts/{token}/giftcards/validate", body, JsonObject.class)
                .thenApply(response -> response.has("valid") && response.get("valid").getAsBoolean())
                .exceptionally(throwable -> false);
    }
    
    @Override
    public CompletableFuture<Boolean> validateCreatorCode(String creatorCode) {
        JsonObject body = new JsonObject();
        body.addProperty("creator_code", creatorCode);
        
        return httpClient.post("/accounts/{token}/creator-codes/validate", body, JsonObject.class)
                .thenApply(response -> response.has("valid") && response.get("valid").getAsBoolean())
                .exceptionally(throwable -> false);
    }
}