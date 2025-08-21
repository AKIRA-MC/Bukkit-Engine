package fr.akiramc.bukkit.tebex.basket;

import fr.akiramc.bukkit.tebex.model.Basket;
import fr.akiramc.bukkit.tebex.model.BasketPackage;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public interface BasketManager {
    
    CompletableFuture<Basket> createBasket();
    
    CompletableFuture<Basket> createBasket(BasketCreateRequest request);
    
    CompletableFuture<Basket> getBasket(String basketIdent);
    
    CompletableFuture<Basket> addPackage(String basketIdent, long packageId);
    
    CompletableFuture<Basket> addPackage(String basketIdent, long packageId, int quantity);
    
    CompletableFuture<Basket> addPackage(String basketIdent, PackageAddRequest request);
    
    CompletableFuture<Void> removePackage(String basketIdent, long packageId);
    
    CompletableFuture<Basket> updatePackageQuantity(String basketIdent, long packageId, int quantity);
    
    CompletableFuture<Basket> giftPackage(String basketIdent, long packageId, String targetUsername);
    
    CompletableFuture<Basket> applyCoupon(String basketIdent, String couponCode);
    
    CompletableFuture<Void> removeCoupon(String basketIdent, long couponId);
    
    CompletableFuture<Basket> applyGiftCard(String basketIdent, String cardCode);
    
    CompletableFuture<Void> removeGiftCard(String basketIdent, long cardId);
    
    CompletableFuture<Basket> applyCreatorCode(String basketIdent, String creatorCode);
    
    CompletableFuture<Void> removeCreatorCode(String basketIdent);
    
    CompletableFuture<Map<String, String>> getAuthUrl(String basketIdent);
    
    CompletableFuture<Map<String, String>> getAuthUrl(String basketIdent, String returnUrl);
    
    String getCheckoutUrl(Basket basket);
    
    class BasketCreateRequest {
        private String completeUrl;
        private String cancelUrl;
        private String custom;
        private String completeAutoRedirect;
        private String ipAddress;
        private String usernameId;
        private String username;
        
        public String getCompleteUrl() {
            return completeUrl;
        }
        
        public BasketCreateRequest setCompleteUrl(String completeUrl) {
            this.completeUrl = completeUrl;
            return this;
        }
        
        public String getCancelUrl() {
            return cancelUrl;
        }
        
        public BasketCreateRequest setCancelUrl(String cancelUrl) {
            this.cancelUrl = cancelUrl;
            return this;
        }
        
        public String getCustom() {
            return custom;
        }
        
        public BasketCreateRequest setCustom(String custom) {
            this.custom = custom;
            return this;
        }
        
        public String getCompleteAutoRedirect() {
            return completeAutoRedirect;
        }
        
        public BasketCreateRequest setCompleteAutoRedirect(String completeAutoRedirect) {
            this.completeAutoRedirect = completeAutoRedirect;
            return this;
        }
        
        public String getIpAddress() {
            return ipAddress;
        }
        
        public BasketCreateRequest setIpAddress(String ipAddress) {
            this.ipAddress = ipAddress;
            return this;
        }
        
        public String getUsernameId() {
            return usernameId;
        }
        
        public BasketCreateRequest setUsernameId(String usernameId) {
            this.usernameId = usernameId;
            return this;
        }
        
        public String getUsername() {
            return username;
        }
        
        public BasketCreateRequest setUsername(String username) {
            this.username = username;
            return this;
        }
    }
    
    class PackageAddRequest {
        private long packageId;
        private int quantity = 1;
        private String type = "single";
        private String variable;
        
        public PackageAddRequest(long packageId) {
            this.packageId = packageId;
        }
        
        public long getPackageId() {
            return packageId;
        }
        
        public PackageAddRequest setPackageId(long packageId) {
            this.packageId = packageId;
            return this;
        }
        
        public int getQuantity() {
            return quantity;
        }
        
        public PackageAddRequest setQuantity(int quantity) {
            this.quantity = quantity;
            return this;
        }
        
        public String getType() {
            return type;
        }
        
        public PackageAddRequest setType(String type) {
            this.type = type;
            return this;
        }
        
        public String getVariable() {
            return variable;
        }
        
        public PackageAddRequest setVariable(String variable) {
            this.variable = variable;
            return this;
        }
    }
}