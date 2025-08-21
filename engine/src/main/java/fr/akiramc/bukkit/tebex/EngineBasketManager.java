package fr.akiramc.bukkit.tebex;

import com.google.gson.JsonObject;
import fr.akiramc.bukkit.tebex.basket.BasketManager;
import fr.akiramc.bukkit.tebex.client.TebexHttpClient;
import fr.akiramc.bukkit.tebex.model.Basket;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class EngineBasketManager implements BasketManager {
    
    private final TebexHttpClient httpClient;
    
    public EngineBasketManager(TebexHttpClient httpClient) {
        this.httpClient = httpClient;
    }
    
    @Override
    public CompletableFuture<Basket> createBasket() {
        return createBasket(new BasketCreateRequest());
    }
    
    @Override
    public CompletableFuture<Basket> createBasket(BasketCreateRequest request) {
        JsonObject body = new JsonObject();
        
        if (request.getCompleteUrl() != null) {
            body.addProperty("complete_url", request.getCompleteUrl());
        }
        if (request.getCancelUrl() != null) {
            body.addProperty("cancel_url", request.getCancelUrl());
        }
        if (request.getCustom() != null) {
            body.addProperty("custom", request.getCustom());
        }
        if (request.getCompleteAutoRedirect() != null) {
            body.addProperty("complete_auto_redirect", request.getCompleteAutoRedirect());
        }
        if (request.getIpAddress() != null) {
            body.addProperty("ip_address", request.getIpAddress());
        }
        if (request.getUsernameId() != null) {
            body.addProperty("username_id", request.getUsernameId());
        }
        if (request.getUsername() != null) {
            body.addProperty("username", request.getUsername());
        }
        
        return httpClient.post("/accounts/{token}/baskets", body, Basket.class);
    }
    
    @Override
    public CompletableFuture<Basket> getBasket(String basketIdent) {
        return httpClient.get("/baskets/" + basketIdent, Basket.class);
    }
    
    @Override
    public CompletableFuture<Basket> addPackage(String basketIdent, long packageId) {
        return addPackage(basketIdent, new PackageAddRequest(packageId));
    }
    
    @Override
    public CompletableFuture<Basket> addPackage(String basketIdent, long packageId, int quantity) {
        PackageAddRequest request = new PackageAddRequest(packageId);
        request.setQuantity(quantity);
        return addPackage(basketIdent, request);
    }
    
    @Override
    public CompletableFuture<Basket> addPackage(String basketIdent, PackageAddRequest request) {
        JsonObject body = new JsonObject();
        body.addProperty("package_id", request.getPackageId());
        body.addProperty("quantity", request.getQuantity());
        body.addProperty("type", request.getType());
        
        if (request.getVariable() != null) {
            body.addProperty("variable", request.getVariable());
        }
        
        return httpClient.post("/baskets/" + basketIdent + "/packages", body, Basket.class);
    }
    
    @Override
    public CompletableFuture<Void> removePackage(String basketIdent, long packageId) {
        return httpClient.delete("/baskets/" + basketIdent + "/packages/" + packageId);
    }
    
    @Override
    public CompletableFuture<Basket> updatePackageQuantity(String basketIdent, long packageId, int quantity) {
        JsonObject body = new JsonObject();
        body.addProperty("quantity", quantity);
        
        return httpClient.put("/baskets/" + basketIdent + "/packages/" + packageId, body, Basket.class);
    }
    
    @Override
    public CompletableFuture<Basket> giftPackage(String basketIdent, long packageId, String targetUsername) {
        JsonObject body = new JsonObject();
        body.addProperty("gift_username", targetUsername);
        
        return httpClient.post("/baskets/" + basketIdent + "/packages/" + packageId + "/gift", body, Basket.class);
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
    public CompletableFuture<Map<String, String>> getAuthUrl(String basketIdent) {
        return getAuthUrl(basketIdent, null);
    }
    
    @Override
    public CompletableFuture<Map<String, String>> getAuthUrl(String basketIdent, String returnUrl) {
        Map<String, String> params = new HashMap<>();
        if (returnUrl != null) {
            params.put("return_url", returnUrl);
        }
        
        return httpClient.get("/accounts/{token}/baskets/" + basketIdent + "/auth", params, Map.class);
    }
    
    @Override
    public String getCheckoutUrl(Basket basket) {
        if (basket == null || basket.getLinks() == null) {
            return null;
        }
        return basket.getLinks().getCheckout();
    }
}